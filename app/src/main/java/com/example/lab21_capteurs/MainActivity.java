package com.example.lab21_capteurs;

import android.hardware.Sensor;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.lab21_capteurs.screen.DeviceInventoryScreen;
import com.example.lab21_capteurs.screen.GestureDetectorScreen;
import com.example.lab21_capteurs.screen.MotionTrackScreen;
import com.example.lab21_capteurs.screen.OrientationScreen;
import com.example.lab21_capteurs.screen.PedometerScreen;
import com.example.lab21_capteurs.screen.SignalPlotScreen;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);

        NavigationView navView = findViewById(R.id.nav_view);
        navView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        if (savedInstanceState == null) {
            switchScreen(new DeviceInventoryScreen());
            navView.setCheckedItem(R.id.nav_inventory);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.nav_inventory) {
            switchScreen(new DeviceInventoryScreen());

        } else if (id == R.id.nav_temperature) {
            switchScreen(SignalPlotScreen.build(
                    Sensor.TYPE_AMBIENT_TEMPERATURE,
                    "Temperature ambiante", "C", false));

        } else if (id == R.id.nav_humidity) {
            switchScreen(SignalPlotScreen.build(
                    Sensor.TYPE_RELATIVE_HUMIDITY,
                    "Humidite relative", "%", false));

        } else if (id == R.id.nav_proximity) {
            switchScreen(SignalPlotScreen.build(
                    Sensor.TYPE_PROXIMITY,
                    "Proximite", "cm", false));

        } else if (id == R.id.nav_magnetic) {
            switchScreen(SignalPlotScreen.build(
                    Sensor.TYPE_MAGNETIC_FIELD,
                    "Champ magnetique", "uT", true));

        } else if (id == R.id.nav_accelerometer) {
            switchScreen(MotionTrackScreen.build(
                    Sensor.TYPE_ACCELEROMETER,
                    "Accelerometre X Y Z"));

        } else if (id == R.id.nav_gravity) {
            switchScreen(MotionTrackScreen.build(
                    Sensor.TYPE_GRAVITY,
                    "Gravite X Y Z"));

        } else if (id == R.id.nav_gyroscope) {
            switchScreen(MotionTrackScreen.build(
                    Sensor.TYPE_GYROSCOPE,
                    "Gyroscope rad/s"));

        } else if (id == R.id.nav_pedometer) {
            switchScreen(new PedometerScreen());

        } else if (id == R.id.nav_compass) {
            switchScreen(new OrientationScreen());

        } else if (id == R.id.nav_activity) {
            switchScreen(new GestureDetectorScreen());
        }

        drawerLayout.closeDrawers();
        return true;
    }

    private void switchScreen(Fragment screen) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_container, screen)
                .commit();
    }
}