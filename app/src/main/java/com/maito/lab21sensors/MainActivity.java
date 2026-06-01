package com.maito.lab21sensors;

import android.hardware.Sensor;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationView;
import com.maito.lab21sensors.fragments.MaitoActivityRecognitionFragment;
import com.maito.lab21sensors.fragments.MaitoCompassFragment;
import com.maito.lab21sensors.fragments.MaitoMotionSensorFragment;
import com.maito.lab21sensors.fragments.MaitoSensorGraphFragment;
import com.maito.lab21sensors.fragments.MaitoSensorsListFragment;
import com.maito.lab21sensors.fragments.MaitoStepCounterFragment;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Lab21 - Sensors");
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        if (savedInstanceState == null) {
            openFragment(new MaitoSensorsListFragment());
            navigationView.setCheckedItem(R.id.menu_sensors);
        }
    }

    private void openFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_sensors) {
            openFragment(new MaitoSensorsListFragment());
        } else if (id == R.id.menu_temperature) {
            openFragment(MaitoSensorGraphFragment.newInstance(Sensor.TYPE_AMBIENT_TEMPERATURE, "Température Ambiante", "FIRST_VALUE"));
        } else if (id == R.id.menu_humidity) {
            openFragment(MaitoSensorGraphFragment.newInstance(Sensor.TYPE_RELATIVE_HUMIDITY, "Humidité Relative", "FIRST_VALUE"));
        } else if (id == R.id.menu_proximity) {
            openFragment(MaitoSensorGraphFragment.newInstance(Sensor.TYPE_PROXIMITY, "Capteur de Proximité", "FIRST_VALUE"));
        } else if (id == R.id.menu_magnetic) {
            openFragment(MaitoSensorGraphFragment.newInstance(Sensor.TYPE_MAGNETIC_FIELD, "Champ Magnétique", "MAGNITUDE"));
        } else if (id == R.id.menu_accelerometer) {
            openFragment(MaitoMotionSensorFragment.newInstance(Sensor.TYPE_ACCELEROMETER, "Accéléromètre"));
        } else if (id == R.id.menu_gravity) {
            openFragment(MaitoMotionSensorFragment.newInstance(Sensor.TYPE_GRAVITY, "Gravité"));
        } else if (id == R.id.menu_gyroscope) {
            openFragment(MaitoMotionSensorFragment.newInstance(Sensor.TYPE_GYROSCOPE, "Gyroscope"));
        } else if (id == R.id.menu_compass) {
            openFragment(new MaitoCompassFragment());
        } else if (id == R.id.menu_steps) {
            openFragment(new MaitoStepCounterFragment());
        } else if (id == R.id.menu_activity) {
            openFragment(new MaitoActivityRecognitionFragment());
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
