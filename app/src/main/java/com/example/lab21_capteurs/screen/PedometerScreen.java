package com.example.lab21_capteurs.screen;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class PedometerScreen extends Fragment implements SensorEventListener {

    private SensorManager sm;
    private Sensor stepSensor;

    private TextView counterTv;
    private TextView statusTv;

    private float sessionStart = -1f;

    private final ActivityResultLauncher<String> permLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            activateSensor();
                        } else {
                            statusTv.setText("Permission refusee par l'utilisateur.");
                            statusTv.setTextColor(Color.parseColor("#E53935"));
                        }
                    });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 48, 32, 32);
        root.setBackgroundColor(Color.parseColor("#F3F4F6"));

        TextView titleTv = new TextView(requireContext());
        titleTv.setText("Podometer de session");
        titleTv.setTextSize(24f);
        titleTv.setTypeface(null, Typeface.BOLD);
        titleTv.setTextColor(Color.parseColor("#E65100"));
        titleTv.setPadding(0, 0, 0, 24);

        statusTv = new TextView(requireContext());
        statusTv.setTextSize(14f);
        statusTv.setTextColor(Color.parseColor("#9E9E9E"));
        statusTv.setPadding(0, 0, 0, 16);

        counterTv = new TextView(requireContext());
        counterTv.setTextSize(19f);
        counterTv.setTypeface(Typeface.MONOSPACE);
        counterTv.setTextColor(Color.parseColor("#212121"));
        counterTv.setText("Initialisation...");

        root.addView(titleTv);
        root.addView(statusTv);
        root.addView(counterTv);

        sm         = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        stepSensor = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (stepSensor == null) {
            statusTv.setText("Capteur de pas absent sur ce dispositif.");
            statusTv.setTextColor(Color.parseColor("#E53935"));
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.ACTIVITY_RECOGNITION)
                   != PackageManager.PERMISSION_GRANTED) {

            permLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION);
        } else {
            activateSensor();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sm.unregisterListener(this);   // economie batterie
    }

    private void activateSensor() {
        statusTv.setText("Capteur actif — marchez avec le telephone");
        statusTv.setTextColor(Color.parseColor("#43A047"));
        sm.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float totalSinceBoot = event.values[0];

        if (sessionStart < 0f) {
            sessionStart = totalSinceBoot;
        }

        int sessionSteps = (int) (totalSinceBoot - sessionStart);
        double distKm    = sessionSteps * 0.00075;
        double calories  = sessionSteps * 0.04;

        counterTv.setText(
                "Depuis redemarrage : " + (int) totalSinceBoot + " pas\n\n"
              + "Session actuelle   : " + sessionSteps         + " pas\n\n"
              + "Distance estimee   : " + String.format("%.2f", distKm)   + " km\n\n"
              + "Calories estimees  : " + String.format("%.1f", calories) + " kcal");
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}