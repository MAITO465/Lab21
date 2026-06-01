package com.maito.lab21sensors.fragments;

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
import java.util.Queue;

public class MaitoActivityRecognitionFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private TextView statusView;
    private TextView activityView;

    private final float[] gravity = new float[3];
    private final Queue<Float> movementWindow = new LinkedList<>();

    private static final int WINDOW_SIZE = 30;
    private static final float ALPHA = 0.8f;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle savedInstanceState) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 64, 32, 32);
        layout.setBackgroundColor(Color.parseColor("#121212"));

        TextView titleView = new TextView(requireContext());
        titleView.setText("Reconnaissance d'Activité");
        titleView.setTextSize(24);
        titleView.setTextColor(Color.parseColor("#FF4081")); // Pink accent
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setPadding(0, 0, 0, 32);

        statusView = new TextView(requireContext());
        statusView.setTextSize(18);
        statusView.setTextColor(Color.parseColor("#BDBDBD"));
        statusView.setPadding(0, 0, 0, 48);

        activityView = new TextView(requireContext());
        activityView.setTextSize(28);
        activityView.setTextColor(Color.parseColor("#00E676"));
        activityView.setTypeface(null, Typeface.BOLD);

        layout.addView(titleView);
        layout.addView(statusView);
        layout.addView(activityView);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        } else {
            statusView.setText("Accéléromètre non détecté.");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        // Low-pass filter to isolate gravity
        gravity[0] = ALPHA * gravity[0] + (1 - ALPHA) * x;
        gravity[1] = ALPHA * gravity[1] + (1 - ALPHA) * y;
        gravity[2] = ALPHA * gravity[2] + (1 - ALPHA) * z;

        // Remove gravity to get pure linear acceleration
        float linearX = x - gravity[0];
        float linearY = y - gravity[1];
        float linearZ = z - gravity[2];

        float movement = (float) Math.sqrt(linearX * linearX + linearY * linearY + linearZ * linearZ);
        
        if (movementWindow.size() >= WINDOW_SIZE) movementWindow.poll();
        movementWindow.add(movement);

        statusView.setText(String.format("X: %.2f | Y: %.2f | Z: %.2f\nIntensité: %.2f", x, y, z, movement));
        activityView.setText(classifyActivity(x, y, z));
    }

    private String classifyActivity(float x, float y, float z) {
        if (movementWindow.size() < WINDOW_SIZE) return "Calibration...";

        float mean = 0f, max = 0f;
        for (float v : movementWindow) {
            mean += v;
            max = Math.max(max, v);
        }
        mean /= movementWindow.size();

        float variance = 0f;
        for (float v : movementWindow) variance += (v - mean) * (v - mean);
        variance /= movementWindow.size();
        
        float standardDeviation = (float) Math.sqrt(variance);

        if (max > 12f) return "🚀 SAUT !";
        if (standardDeviation > 1.5f) return "🚶 MARCHE";
        if (Math.abs(z) > 8.5f) return "📱 TÉLÉPHONE À PLAT";
        if (Math.abs(y) > 7f || Math.abs(x) > 7f) return "🧍 DEBOUT / ASSIS";
        
        return "🧘 STABLE";
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
