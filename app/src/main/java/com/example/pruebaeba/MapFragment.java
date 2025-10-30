package com.example.pruebaeba;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.Random;

public class MapFragment extends SupportMapFragment implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Marker marker;
    private final float[] markerColors = {
            BitmapDescriptorFactory.HUE_RED,
            BitmapDescriptorFactory.HUE_ORANGE,
            BitmapDescriptorFactory.HUE_YELLOW,
            BitmapDescriptorFactory.HUE_GREEN,
            BitmapDescriptorFactory.HUE_CYAN,
            BitmapDescriptorFactory.HUE_AZURE,
            BitmapDescriptorFactory.HUE_BLUE,
            BitmapDescriptorFactory.HUE_VIOLET,
            BitmapDescriptorFactory.HUE_MAGENTA
    };
    private final Random random = new Random();

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker in Santa Cruz and move the camera
        LatLng santaCruz = new LatLng(-17.7833, -63.1833);
        marker = mMap.addMarker(new MarkerOptions().position(santaCruz).title("Marker in Santa Cruz"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(santaCruz, 12));
    }

    public void onDeviceMoved() {
        if (marker != null) {
            int randomIndex = random.nextInt(markerColors.length);
            float randomColor = markerColors[randomIndex];
            marker.setIcon(BitmapDescriptorFactory.defaultMarker(randomColor));
            marker.setTitle("Device Moved!");
        }
    }
}