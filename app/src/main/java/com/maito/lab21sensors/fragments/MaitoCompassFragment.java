package com.maito.lab21sensors.fragments;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MaitoCompassFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor magnetometer;

    private TextView titleView;
    private TextView directionView;

    private final float[] gravityValues = new float[3];
    private final float[] magneticValues = new float[3];

    private boolean hasGravity = false;
    private boolean hasMagnetic = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle savedInstanceState) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 64, 32, 32);
        layout.setBackgroundColor(Color.parseColor("#121212"));
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        titleView = new TextView(requireContext());
        titleView.setText("Boussole Numérique");
        titleView.setTextSize(24);
        titleView.setTextColor(Color.parseColor("#D500F9")); // Purple accent
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setPadding(0, 0, 0, 64);

        directionView = new TextView(requireContext());
        directionView.setTextSize(32);
        directionView.setTextColor(Color.parseColor("#FFFFFF"));
        directionView.setGravity(Gravity.CENTER);

        layout.addView(titleView);
        layout.addView(directionView);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accelerometer != null) sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        if (magnetometer != null) sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);

        if (accelerometer == null || magnetometer == null) {
            directionView.setText("Boussole indisponible : capteurs manquants.");
            directionView.setTextSize(20);
            directionView.setTextColor(Color.parseColor("#FF5252"));
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, gravityValues, 0, 3);
            hasGravity = true;
        }

        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, magneticValues, 0, 3);
            hasMagnetic = true;
        }

        if (hasGravity && hasMagnetic) {
            float[] rotationMatrix = new float[9];
            float[] orientation = new float[3];

            if (SensorManager.getRotationMatrix(rotationMatrix, null, gravityValues, magneticValues)) {
                SensorManager.getOrientation(rotationMatrix, orientation);
                float azimuthDegrees = (float) Math.toDegrees(orientation[0]);
                if (azimuthDegrees < 0) azimuthDegrees += 360;

                directionView.setText(String.format("Direction : %.1f°\n\n[ %s ]", azimuthDegrees, getDirectionName(azimuthDegrees)));
            }
        }
    }

    private String getDirectionName(float degree) {
        if (degree >= 337.5 || degree < 22.5) return "Nord";
        else if (degree < 67.5) return "Nord-Est";
        else if (degree < 112.5) return "Est";
        else if (degree < 157.5) return "Sud-Est";
        else if (degree < 202.5) return "Sud";
        else if (degree < 247.5) return "Sud-Ouest";
        else if (degree < 292.5) return "Ouest";
        else return "Nord-Ouest";
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
