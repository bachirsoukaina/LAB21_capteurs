package com.example.lab21_capteurs.screen;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.lab21_capteurs.widget.WaveGraphView;

public class SignalPlotScreen extends Fragment implements SensorEventListener {

    private static final String ARG_TYPE  = "sp_type";
    private static final String ARG_LABEL = "sp_label";
    private static final String ARG_UNIT  = "sp_unit";
    private static final String ARG_NORM  = "sp_norm";

    private SensorManager sm;
    private Sensor probe;

    private TextView readoutTv;
    private TextView statusTv;
    private WaveGraphView waveView;

    private int    probeType;
    private String probeLabel;
    private String probeUnit;
    private boolean useNorm;

    private final Handler simHandler = new Handler(Looper.getMainLooper());
    private float tick = 0f;

    // ── factory ──────────────────────────────────────────────
    public static SignalPlotScreen build(int type, String label,
                                         String unit, boolean norm) {
        SignalPlotScreen scr = new SignalPlotScreen();
        Bundle b = new Bundle();
        b.putInt(ARG_TYPE, type);
        b.putString(ARG_LABEL, label);
        b.putString(ARG_UNIT, unit);
        b.putBoolean(ARG_NORM, norm);
        scr.setArguments(b);
        return scr;
    }

    // ── cycle de vie ─────────────────────────────────────────
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        Bundle args = requireArguments();
        probeType  = args.getInt(ARG_TYPE);
        probeLabel = args.getString(ARG_LABEL, "Capteur");
        probeUnit  = args.getString(ARG_UNIT, "");
        useNorm    = args.getBoolean(ARG_NORM, false);

        sm    = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        probe = sm.getDefaultSensor(probeType);

        // ── mise en page ──────────────────────────────────────
        ScrollView scroll = new ScrollView(requireContext());
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(Color.parseColor("#F3F4F6"));
        scroll.addView(root);

        TextView titleTv = new TextView(requireContext());
        titleTv.setText(probeLabel);
        titleTv.setTextSize(22f);
        titleTv.setTypeface(null, Typeface.BOLD);
        titleTv.setTextColor(Color.parseColor("#7C4DFF"));
        titleTv.setPadding(0, 0, 0, 12);

        statusTv = new TextView(requireContext());
        statusTv.setTextSize(13f);
        statusTv.setTextColor(Color.parseColor("#9E9E9E"));
        statusTv.setPadding(0, 0, 0, 6);

        readoutTv = new TextView(requireContext());
        readoutTv.setTextSize(18f);
        readoutTv.setTextColor(Color.parseColor("#212121"));
        readoutTv.setPadding(0, 0, 0, 18);

        waveView = new WaveGraphView(requireContext());
        waveView.setUnitLabel(probeUnit);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 520);
        lp.setMargins(0, 0, 0, 20);
        waveView.setLayoutParams(lp);

        root.addView(titleTv);
        root.addView(statusTv);
        root.addView(readoutTv);
        root.addView(waveView);

        return scroll;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (probe != null) {
            statusTv.setText("Capteur physique actif");
            statusTv.setTextColor(Color.parseColor("#43A047"));
            sm.registerListener(this, probe, SensorManager.SENSOR_DELAY_UI);
        } else {
            statusTv.setText("Capteur absent — simulation active");
            statusTv.setTextColor(Color.parseColor("#FB8C00"));
            launchSimulation();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sm.unregisterListener(this);
        simHandler.removeCallbacksAndMessages(null);
    }

    // ── SensorEventListener ───────────────────────────────────
    @Override
    public void onSensorChanged(SensorEvent event) {
        float val = useNorm ? magnitude(event.values) : event.values[0];
        applyReading(val);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    // ── helpers ───────────────────────────────────────────────
    private float magnitude(float[] v) {
        return (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
    }

    private void applyReading(float val) {
        readoutTv.setText(String.format("Valeur : %.4f %s", val, probeUnit));
        waveView.push(val);
    }

    private void launchSimulation() {
        simHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                tick++;
                float v;
                if      (probeType == Sensor.TYPE_AMBIENT_TEMPERATURE)
                    v = 22f + 4f * (float) Math.sin(tick / 6f);
                else if (probeType == Sensor.TYPE_RELATIVE_HUMIDITY)
                    v = 60f + 18f * (float) Math.cos(tick / 8f);
                else if (probeType == Sensor.TYPE_PROXIMITY)
                    v = (tick % 8) < 4 ? 0f : 5f;
                else if (probeType == Sensor.TYPE_MAGNETIC_FIELD)
                    v = 40f + 12f * (float) Math.sin(tick / 5f);
                else
                    v = (float) Math.sin(tick / 3f);

                applyReading(v);
                simHandler.postDelayed(this, 900);
            }
        }, 900);
    }
}