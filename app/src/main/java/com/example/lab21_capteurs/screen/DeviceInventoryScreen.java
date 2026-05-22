package com.example.lab21_capteurs.screen;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.lab21_capteurs.helper.SensorInfoBuilder;

import java.util.List;

public class DeviceInventoryScreen extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        ScrollView scroll = new ScrollView(requireContext());

        LinearLayout column = new LinearLayout(requireContext());
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(28, 28, 28, 28);
        column.setBackgroundColor(Color.parseColor("#F3F4F6"));
        scroll.addView(column);

        SensorManager sm = (SensorManager)
                requireActivity().getSystemService(Context.SENSOR_SERVICE);

        List<Sensor> catalog = sm.getSensorList(Sensor.TYPE_ALL);

        // En-tête
        TextView header = new TextView(requireContext());
        header.setText("Inventaire — " + catalog.size() + " capteur(s) detecte(s)");
        header.setTextSize(18f);
        header.setTypeface(null, Typeface.BOLD);
        header.setTextColor(Color.parseColor("#7C4DFF"));
        header.setPadding(8, 0, 0, 28);
        column.addView(header);

        for (int i = 0; i < catalog.size(); i++) {
            Sensor sensor = catalog.get(i);

            // numéro
            TextView num = new TextView(requireContext());
            num.setText("[ " + (i + 1) + " ]");
            num.setTextSize(12f);
            num.setTextColor(Color.parseColor("#9E9E9E"));
            num.setPadding(12, 8, 0, 2);
            column.addView(num);

            // carte capteur
            TextView card = new TextView(requireContext());
            card.setText(SensorInfoBuilder.buildCard(sensor));
            card.setTextSize(13f);
            card.setTextColor(Color.parseColor("#212121"));
            card.setTypeface(Typeface.MONOSPACE);
            card.setPadding(20, 16, 20, 16);
            card.setBackgroundColor(Color.WHITE);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 14);
            card.setLayoutParams(lp);
            column.addView(card);
        }

        return scroll;
    }
}