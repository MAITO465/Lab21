package com.maito.lab21sensors.utils;

import android.hardware.Sensor;

public class SensorFormatter {

    public static String format(Sensor sensor) {
        return "ID : " + sensor.getId() + "\n"
                + "Nom : " + sensor.getName() + "\n"
                + "Fabricant : " + sensor.getVendor() + "\n"
                + "Version : " + sensor.getVersion() + "\n"
                + "Type String : " + sensor.getStringType() + "\n"
                + "Type Int : " + sensor.getType() + "\n"
                + "Résolution : " + sensor.getResolution() + "\n"
                + "Énergie : " + sensor.getPower() + " mA\n"
                + "Portée Max : " + sensor.getMaximumRange() + "\n"
                + "Délai Min : " + sensor.getMinDelay() + " µs\n";
    }
}
