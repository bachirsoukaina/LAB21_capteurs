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

import com.example.lab21_capteurs.widget.WaveGraphView;

public class MotionTrackScreen extends Fragment implements SensorEventListener {

    private static final String ARG_TYPE  = "mt_type";
    private static final String ARG_LABEL = "mt_label";

    private SensorManager sm;
    private Sensor motionSensor;

    private TextView axisTv;
    private TextView statusTv;
    private WaveGraphView waveView;

    private int    motionType;
    private String motionLabel;

    // ── factory ──────────────────────────────────────────────
    public static MotionTrackScreen build(int type, String label) {
        MotionTrackScreen scr = new MotionTrackScreen();
        Bundle b = new Bundle();
        b.putInt(ARG_TYPE, type);
        b.putString(ARG_LABEL, label);
        scr.setArguments(b);
        return scr;
    }

    // ── cycle de vie ─────────────────────────────────────────
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        motionType  = requireArguments().getInt(ARG_TYPE);
        motionLabel = requireArguments().getString(ARG_LABEL, "Mouvement");

        sm           = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        motionSensor = sm.getDefaultSensor(motionType);

        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(Color.parseColor("#F3F4F6"));

        TextView titleTv = new TextView(requireContext());
        titleTv.setText(motionLabel);
        titleTv.setTextSize(22f);
        titleTv.setTypeface(null, Typeface.BOLD);
        titleTv.setTextColor(Color.parseColor("#00897B"));
        titleTv.setPadding(0, 0, 0, 12);

        statusTv = new TextView(requireContext());
        statusTv.setTextSize(13f);
        statusTv.setTextColor(Color.parseColor("#9E9E9E"));
        statusTv.setPadding(0, 0, 0, 8);

        axisTv = new TextView(requireContext());
        axisTv.setTextSize(17f);
        axisTv.setTypeface(Typeface.MONOSPACE);
        axisTv.setTextColor(Color.parseColor("#212121"));
        axisTv.setPadding(0, 0, 0, 18);

        String unit = (motionType == Sensor.TYPE_GYROSCOPE) ? "rad/s" : "m/s2";
        waveView = new WaveGraphView(requireContext());
        waveView.setUnitLabel(unit);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 520);
        lp.setMargins(0, 0, 0, 20);
        waveView.setLayoutParams(lp);

        root.addView(titleTv);
        root.addView(statusTv);
        root.addView(axisTv);
        root.addView(waveView);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (motionSensor != null) {
            statusTv.setText("Capteur physique actif");
            statusTv.setTextColor(Color.parseColor("#43A047"));
            sm.registerListener(this, motionSensor, SensorManager.SENSOR_DELAY_GAME);
        } else {
            statusTv.setText("Capteur indisponible sur ce dispositif.");
            statusTv.setTextColor(Color.parseColor("#E53935"));
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sm.unregisterListener(this);
    }

    // ── SensorEventListener ───────────────────────────────────
    @Override
    public void onSensorChanged(SensorEvent event) {
        float ax = event.values[0];
        float ay = event.values[1];
        float az = event.values[2];
        float mag = (float) Math.sqrt(ax * ax + ay * ay + az * az);

        axisTv.setText(String.format(
                "X    : %9.4f\nY    : %9.4f\nZ    : %9.4f\n||v|| : %9.4f",
                ax, ay, az, mag));

        waveView.push(mag);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}