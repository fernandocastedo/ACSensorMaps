package com.example.pruebaeba;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AccelerometerFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor magnetometer;

    private TextView xValue, yValue, zValue, orientationText;

    private float[] gravity = new float[3];
    private float[] geomagnetic = new float[3];
    private float[] rotationMatrix = new float[9];
    private float[] inclinationMatrix = new float[9];
    private float[] orientation = new float[3];

    private OnDeviceMovedListener listener;
    private long lastUpdate = 0;

    public interface OnDeviceMovedListener {
        void onDeviceMoved();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnDeviceMovedListener) {
            listener = (OnDeviceMovedListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnDeviceMovedListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_accelerometer, container, false);
        xValue = view.findViewById(R.id.accelerometer_x);
        yValue = view.findViewById(R.id.accelerometer_y);
        zValue = view.findViewById(R.id.accelerometer_z);
        orientationText = view.findViewById(R.id.orientation);

        sensorManager = (SensorManager) getActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        final float alpha = 0.97f;

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0];
            gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1];
            gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2];

            xValue.setText(String.format("X: %.2f", event.values[0]));
            yValue.setText(String.format("Y: %.2f", event.values[1]));
            zValue.setText(String.format("Z: %.2f", event.values[2]));

            long currentTime = System.currentTimeMillis();
            if ((currentTime - lastUpdate) > 2000) {
                if (Math.abs(event.values[0]) > 5 || Math.abs(event.values[1]) > 5 || Math.abs(event.values[2]) > 9.8 + 5) {
                    if (listener != null) {
                        listener.onDeviceMoved();
                        lastUpdate = currentTime;
                    }
                }
            }
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            geomagnetic[0] = alpha * geomagnetic[0] + (1 - alpha) * event.values[0];
            geomagnetic[1] = alpha * geomagnetic[1] + (1 - alpha) * event.values[1];
            geomagnetic[2] = alpha * geomagnetic[2] + (1 - alpha) * event.values[2];
        }

        boolean success = SensorManager.getRotationMatrix(rotationMatrix, inclinationMatrix, gravity, geomagnetic);
        if (success) {
            SensorManager.getOrientation(rotationMatrix, orientation);
            float azimuthInRadians = orientation[0];
            float azimuthInDegrees = (float) Math.toDegrees(azimuthInRadians);
            if (azimuthInDegrees < 0.0f) {
                azimuthInDegrees += 360.0f;
            }
            orientationText.setText(getCardinalDirection(azimuthInDegrees));
        }
    }

    private String getCardinalDirection(float azimuth) {
        if (azimuth >= 315 || azimuth < 45) return "N";
        if (azimuth >= 45 && azimuth < 135) return "E";
        if (azimuth >= 135 && azimuth < 225) return "S";
        if (azimuth >= 225 && azimuth < 315) return "W";
        return "-";
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }
}