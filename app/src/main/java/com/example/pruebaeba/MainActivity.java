package com.example.pruebaeba;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements AccelerometerFragment.OnDeviceMovedListener {

    private MapFragment mapFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mapFragment = (MapFragment) getSupportFragmentManager().findFragmentById(R.id.map_fragment_container);
    }

    @Override
    public void onDeviceMoved() {
        if (mapFragment != null) {
            mapFragment.onDeviceMoved();
        }
    }
}