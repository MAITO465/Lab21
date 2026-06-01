package com.maito.lab21sensors.fragments;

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
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.maito.lab21sensors.views.MaitoLineChartView;

public class MaitoSensorGraphFragment extends Fragment implements SensorEventListener {

    private static final String ARG_SENSOR_TYPE = "sensor_type";
    private static final String ARG_TITLE = "title";
    private static final String ARG_MODE = "mode";

    private SensorManager sensorManager;
    private Sensor sensor;

    private TextView valueView;
    private MaitoLineChartView chartView;

    private int sensorType;
    private String title;
    private String mode;

    private final Handler simulationHandler = new Handler(Looper.getMainLooper());
    private float simulationTime = 0f;

    public static MaitoSensorGraphFragment newInstance(int sensorType, String title, String mode) {
        MaitoSensorGraphFragment fragment = new MaitoSensorGraphFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SENSOR_TYPE, sensorType);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_MODE, mode);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle savedInstanceState) {
        sensorType = requireArguments().getInt(ARG_SENSOR_TYPE);
        title = requireArguments().getString(ARG_TITLE);
        mode = requireArguments().getString(ARG_MODE);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        sensor = sensorManager.getDefaultSensor(sensorType);

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.parseColor("#121212"));

        TextView titleView = new TextView(requireContext());
        titleView.setText(title);
        titleView.setTextSize(24);
        titleView.setTextColor(Color.parseColor("#00E676"));
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setPadding(0, 0, 0, 24);

        valueView = new TextView(requireContext());
        valueView.setTextSize(20);
        valueView.setTextColor(Color.parseColor("#FFFFFF"));
        valueView.setPadding(0, 0, 0, 32);

        chartView = new MaitoLineChartView(requireContext());
        chartView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 800));

        layout.addView(titleView);
        layout.addView(valueView);
        layout.addView(chartView);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sensor != null) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            valueView.setText("Simulation activée (Capteur absent)");
            startSimulation();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
        simulationHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float value = extractValue(event.values);
        updateUi(value);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private float extractValue(float[] values) {
        if ("MAGNITUDE".equals(mode)) {
            return (float) Math.sqrt(values[0] * values[0] + values[1] * values[1] + values[2] * values[2]);
        }
        return values[0];
    }

    private void updateUi(float value) {
        valueView.setText(String.format("Valeur Actuelle : %.2f", value));
        chartView.addValue(value);
    }

    private void startSimulation() {
        simulationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                simulationTime++;
                float value;
                float noise = (float) (Math.random() - 0.5f) * 2f; // Bruit aléatoire

                if (sensorType == Sensor.TYPE_AMBIENT_TEMPERATURE) {
                    value = 24f + (float) Math.sin(simulationTime / 5f) * 3f + noise;
                } else if (sensorType == Sensor.TYPE_RELATIVE_HUMIDITY) {
                    value = 55f + (float) Math.sin(simulationTime / 7f) * 15f + noise * 2;
                } else if (sensorType == Sensor.TYPE_PROXIMITY) {
                    value = Math.random() > 0.8 ? 0f : 5f;
                } else if (sensorType == Sensor.TYPE_MAGNETIC_FIELD) {
                    value = 45f + (float) Math.sin(simulationTime / 4f) * 10f + noise * 3;
                } else {
                    value = (float) Math.sin(simulationTime) + noise;
                }

                updateUi(value);
                simulationHandler.postDelayed(this, 800); // 800ms pour plus de fluidité
            }
        }, 800);
    }
}
