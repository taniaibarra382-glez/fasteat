package com.example.fasteattania.location;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class GeofenceHelper {

    public interface OnGeofenceResultListener {
        void onResult(GeofenceResult result);
    }

    private final FusedLocationProviderClient fusedLocationClient;

    public static final double CAMPUS_LAT = 19.432608;
    public static final double CAMPUS_LNG = -99.133209;
    public static final double MAX_DISTANCE_KM = 3.0;

    public GeofenceHelper(Context context) {
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context.getApplicationContext());
    }

    @SuppressLint("MissingPermission")
    public void fetchCurrentLocation(boolean simulateCampus, OnGeofenceResultListener listener) {
        if (listener == null) return;

        if (simulateCampus) {
            listener.onResult(new GeofenceResult(0.45, true, true));
            return;
        }

        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            float distanceMeters = calculateDistanceMeters(
                                    location.getLatitude(),
                                    location.getLongitude(),
                                    CAMPUS_LAT,
                                    CAMPUS_LNG
                            );
                            double distKm = distanceMeters / 1000.0;
                            double roundedKm = Math.round(distKm * 100.0) / 100.0;
                            listener.onResult(new GeofenceResult(
                                    roundedKm,
                                    distKm <= MAX_DISTANCE_KM,
                                    false
                            ));
                        } else {
                            listener.onResult(new GeofenceResult(0.8, true, true));
                        }
                    })
                    .addOnFailureListener(e -> listener.onResult(new GeofenceResult(0.8, true, true)));
        } catch (Exception e) {
            listener.onResult(new GeofenceResult(0.8, true, true));
        }
    }

    private float calculateDistanceMeters(double startLat, double startLng, double endLat, double endLng) {
        float[] results = new float[1];
        Location.distanceBetween(startLat, startLng, endLat, endLng, results);
        return results[0];
    }
}
