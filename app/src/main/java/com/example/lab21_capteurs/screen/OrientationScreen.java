package com.example.lab21_capteurs.screen;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.lab21_capteurs.helper.SensorInfoBuilder;

public class OrientationScreen extends Fragment implements SensorEventListener {

    private SensorManager sm;
    private Sensor accelSensor;
    private Sensor magSensor;

    private TextView compassTv;
    private TextView statusTv;

    private final float[] accelData = new float[3];
    private final float[] magData   = new float[3];

    private boolean accelReady = false;
    private boolean magReady   = false;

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
        titleTv.setText("Boussole numerique");
        titleTv.setTextSize(24f);
        titleTv.setTypeface(null, Typeface.BOLD);
        titleTv.setTextColor(Color.parseColor("#1565C0"));
        titleTv.setPadding(0, 0, 0, 20);

        statusTv = new TextView(requireContext());
        statusTv.setTextSize(13f);
        statusTv.setTextColor(Color.parseColor("#9E9E9E"));
        statusTv.setPadding(0, 0, 0, 14);

        compassTv = new TextView(requireContext());
        compassTv.setTextSize(20f);
        compassTv.setTypeface(Typeface.MONOSPACE);
        compassTv.setTextColor(Color.parseColor("#212121"));
        compassTv.setText("Calcul en cours...");

        root.addView(titleTv);
        root.addView(statusTv);
        root.addView(compassTv);

        sm          = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accelSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magSensor   = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();

        boolean ok = true;

        if (accelSensor != null) {
            sm.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_UI);
        } else {
            ok = false;
        }

        if (magSensor != null) {
            sm.registerListener(this, magSensor, SensorManager.SENSOR_DELAY_UI);
        } else {
            ok = false;
        }

        if (ok) {
            statusTv.setText("Accelerometre + magnetometre actifs");
            statusTv.setTextColor(Color.parseColor("#43A047"));
        } else {
            statusTv.setText("Un ou plusieurs capteurs manquants.");
            statusTv.setTextColor(Color.parseColor("#E53935"));
            compassTv.setText("Boussole indisponible.");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sm.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, accelData, 0, 3);
            accelReady = true;
        }

        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, magData, 0, 3);
            magReady = true;
        }

        if (!accelReady || !magReady) return;

        float[] rotMatrix = new float[9];
        float[] incMatrix = new float[9];
        float[] angles    = new float[3];

        boolean computed = SensorManager.getRotationMatrix(
                rotMatrix, incMatrix, accelData, magData);

        if (!computed) return;

        SensorManager.getOrientation(rotMatrix, angles);

        float azimuth = (float) Math.toDegrees(angles[0]);
        float pitch   = (float) Math.toDegrees(angles[1]);
        float roll    = (float) Math.toDegrees(angles[2]);

        if (azimuth < 0f) azimuth += 360f;

        String label = SensorInfoBuilder.compassLabel(azimuth);

        compassTv.setText(
                "Azimut    : " + String.format("%6.1f", azimuth) + " deg\n"
              + "Pitch     : " + String.format("%6.1f", pitch)   + " deg\n"
              + "Roll      : " + String.format("%6.1f", roll)    + " deg\n\n"
              + "Direction : " + label);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}