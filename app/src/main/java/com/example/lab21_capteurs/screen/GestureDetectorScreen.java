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

import java.util.LinkedList;

public class GestureDetectorScreen extends Fragment implements SensorEventListener {

    private SensorManager sm;
    private Sensor accel;

    private TextView activityTv;
    private TextView debugTv;
    private TextView statusTv;

    private final float[] gravityEst = new float[3];
    private final LinkedList<Float> energyWindow = new LinkedList<>();

    private static final int   WINDOW   = 40;
    private static final float ALPHA    = 0.82f;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 40, 28, 28);
        root.setBackgroundColor(Color.parseColor("#F3F4F6"));

        TextView titleTv = new TextView(requireContext());
        titleTv.setText("Detection d'activite");
        titleTv.setTextSize(22f);
        titleTv.setTypeface(null, Typeface.BOLD);
        titleTv.setTextColor(Color.parseColor("#AD1457"));
        titleTv.setPadding(0, 0, 0, 16);

        statusTv = new TextView(requireContext());
        statusTv.setTextSize(13f);
        statusTv.setTextColor(Color.parseColor("#9E9E9E"));
        statusTv.setPadding(0, 0, 0, 16);

        activityTv = new TextView(requireContext());
        activityTv.setTextSize(26f);
        activityTv.setTypeface(null, Typeface.BOLD);
        activityTv.setTextColor(Color.parseColor("#AD1457"));
        activityTv.setPadding(0, 0, 0, 24);

        debugTv = new TextView(requireContext());
        debugTv.setTextSize(13f);
        debugTv.setTypeface(Typeface.MONOSPACE);
        debugTv.setTextColor(Color.parseColor("#757575"));

        root.addView(titleTv);
        root.addView(statusTv);
        root.addView(activityTv);
        root.addView(debugTv);

        sm    = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accel != null) {
            statusTv.setText("Accelerometre actif — bougez le telephone");
            statusTv.setTextColor(Color.parseColor("#43A047"));
            sm.registerListener(this, accel, SensorManager.SENSOR_DELAY_GAME);
        } else {
            statusTv.setText("Accelerometre absent.");
            statusTv.setTextColor(Color.parseColor("#E53935"));
            activityTv.setText("Indisponible");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sm.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float rx = event.values[0];
        float ry = event.values[1];
        float rz = event.values[2];

        // filtre passe-bas → estimation gravite
        gravityEst[0] = ALPHA * gravityEst[0] + (1 - ALPHA) * rx;
        gravityEst[1] = ALPHA * gravityEst[1] + (1 - ALPHA) * ry;
        gravityEst[2] = ALPHA * gravityEst[2] + (1 - ALPHA) * rz;

        // acceleration lineaire (sans gravite)
        float lx = rx - gravityEst[0];
        float ly = ry - gravityEst[1];
        float lz = rz - gravityEst[2];

        float energy = (float) Math.sqrt(lx * lx + ly * ly + lz * lz);

        if (energyWindow.size() >= WINDOW) energyWindow.poll();
        energyWindow.add(energy);

        if (energyWindow.size() < WINDOW) {
            activityTv.setText("Calibration...");
            return;
        }

        // statistiques sur la fenetre
        float sum = 0f, peak = 0f;
        for (float v : energyWindow) {
            sum += v;
            if (v > peak) peak = v;
        }
        float avg = sum / energyWindow.size();

        float variance = 0f;
        for (float v : energyWindow)
            variance += (v - avg) * (v - avg);
        variance /= energyWindow.size();
        float sigma = (float) Math.sqrt(variance);

        // classification
        String detected = classify(rx, ry, rz, avg, sigma, peak);
        activityTv.setText(detected);

        debugTv.setText(String.format(
                "Energie moy : %.3f\n"
              + "Ecart-type  : %.3f\n"
              + "Pic max     : %.3f\n"
              + "Grav est. Z : %.3f",
                avg, sigma, peak, gravityEst[2]));
    }

    private String classify(float rx, float ry, float rz,
                             float avg, float sigma, float peak) {

        if (peak   > 12f)  return "Choc ou Saut";
        if (sigma  > 1.5f) return "Marche detectee";
        if (sigma  > 0.6f) return "Mouvement lent";

        float absZ = Math.abs(rz);
        float absY = Math.abs(ry);
        float absX = Math.abs(rx);

        if (absZ > 8.5f)  return "Telephone a plat";
        if (absY > 7.5f)  return "Position verticale";
        if (absX > 7.5f)  return "Position laterale";

        return "Position stable";
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}