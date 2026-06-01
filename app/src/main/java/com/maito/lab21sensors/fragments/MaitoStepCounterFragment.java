package com.maito.lab21sensors.fragments;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class MaitoStepCounterFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private TextView infoView;

    private float initialSteps = -1;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) startSensor();
                else infoView.setText("Permission REFUSÉE. Impossible de compter les pas.");
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle savedInstanceState) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 64, 32, 32);
        layout.setBackgroundColor(Color.parseColor("#121212"));
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView titleView = new TextView(requireContext());
        titleView.setText("Compteur de Pas");
        titleView.setTextSize(24);
        titleView.setTextColor(Color.parseColor("#FFC107")); // Amber
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setPadding(0, 0, 0, 64);

        infoView = new TextView(requireContext());
        infoView.setTextSize(22);
        infoView.setTextColor(Color.parseColor("#FFFFFF"));
        infoView.setGravity(Gravity.CENTER);

        layout.addView(titleView);
        layout.addView(infoView);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (stepCounterSensor == null) {
            infoView.setText("Capteur de pas INDISPONIBLE.");
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && 
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION);
        } else {
            startSensor();
        }
    }

    private void startSensor() {
        sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float totalSteps = event.values[0];
        if (initialSteps < 0) initialSteps = totalSteps;

        int sessionSteps = (int) (totalSteps - initialSteps);
        infoView.setText(String.format("Pas depuis boot : %d\n\n👣 Pas Session : %d", (int) totalSteps, sessionSteps));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
