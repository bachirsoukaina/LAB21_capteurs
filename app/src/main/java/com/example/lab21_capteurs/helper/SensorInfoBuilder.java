package com.example.lab21_capteurs.helper;

import android.hardware.Sensor;

public class SensorInfoBuilder {

    private SensorInfoBuilder() {}

    public static String buildCard(Sensor s) {
        long minDelayUs = s.getMinDelay();
        float maxFreqHz = minDelayUs > 0 ? 1_000_000f / minDelayUs : 0f;

        return "Nom         : " + s.getName()         + "\n"
             + "Fabricant   : " + s.getVendor()       + "\n"
             + "Version     : " + s.getVersion()      + "\n"
             + "Type texte  : " + s.getStringType()   + "\n"
             + "Int Type    : " + s.getType()         + "\n"
             + "Resolution  : " + s.getResolution()   + "\n"
             + "Energie     : " + s.getPower()        + " mA\n"
             + "Maximum Range : " + s.getMaximumRange() + "\n"
             + "Min Delay   : " + minDelayUs          + " us\n"
             + "Freq max    : " + String.format("%.1f", maxFreqHz) + " Hz\n";
    }

    public static String compassLabel(float deg) {
        if (deg < 0f)   deg += 360f;
        deg = deg % 360f;

        if (deg < 22.5f  || deg >= 337.5f) return "Nord";
        if (deg < 67.5f)                   return "Nord-Est";
        if (deg < 112.5f)                  return "Est";
        if (deg < 157.5f)                  return "Sud-Est";
        if (deg < 202.5f)                  return "Sud";
        if (deg < 247.5f)                  return "Sud-Ouest";
        if (deg < 292.5f)                  return "Ouest";
        return "Nord-Ouest";
    }
}