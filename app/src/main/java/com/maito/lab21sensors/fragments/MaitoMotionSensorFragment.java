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

import com.maito.lab21sensors.views.MaitoLineChartView;

public class MaitoMotionSensorFragment extends Fragment implements SensorEventListener {

    private static final String ARG_SENSOR_TYPE = "sensor_type";
    private static final String ARG_TITLE = "title";

    private SensorManager sensorManager;
    private Sensor sensor;

    private TextView valuesView;
    private MaitoLineChartView chartView;

    private int sensorType;
    private String title;

    public static MaitoMotionSensorFragment newInstance(int sensorType, String title) {
        MaitoMotionSensorFragment fragment = new MaitoMotionSensorFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SENSOR_TYPE, sensorType);
        args.putString(ARG_TITLE, title);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle savedInstanceState) {
        sensorType = requireArguments().getInt(ARG_SENSOR_TYPE);
        title = requireArguments().getString(ARG_TITLE);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        sensor = sensorManager.getDefaultSensor(sensorType);

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.parseColor("#121212"));

        TextView titleView = new TextView(requireContext());
        titleView.setText(title);
        titleView.setTextSize(24);
        titleView.setTextColor(Color.parseColor("#00E5FF"));
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setPadding(0, 0, 0, 24);

        valuesView = new TextView(requireContext());
        valuesView.setTextSize(18);
        valuesView.setTextColor(Color.parseColor("#FFFFFF"));
        valuesView.setPadding(0, 24, 0, 32);
        valuesView.setLineSpacing(10, 1.2f);

        chartView = new MaitoLineChartView(requireContext());
        chartView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 800));

        layout.addView(titleView);
        layout.addView(valuesView);
        layout.addView(chartView);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sensor != null) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            valuesView.setText("Ce capteur n'est pas disponible sur cet appareil.");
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
        float magnitude = (float) Math.sqrt(x * x + y * y + z * z);

        valuesView.setText(String.format("X : %.3f\nY : %.3f\nZ : %.3f\nNorme Globale : %.3f", x, y, z, magnitude));
        chartView.addValue(magnitude);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
