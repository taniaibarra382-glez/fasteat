package com.example.fasteattania.location;

import java.util.Objects;

public class GeofenceResult {
    private final double distanceKm;
    private final boolean isWithinGeofence;
    private final boolean isSimulated;
    private final String locationName;

    public GeofenceResult(double distanceKm, boolean isWithinGeofence, boolean isSimulated, String locationName) {
        this.distanceKm = distanceKm;
        this.isWithinGeofence = isWithinGeofence;
        this.isSimulated = isSimulated;
        this.locationName = locationName != null ? locationName : "Campus Central Cafetería";
    }

    public GeofenceResult(double distanceKm, boolean isWithinGeofence, boolean isSimulated) {
        this(distanceKm, isWithinGeofence, isSimulated, "Campus Central Cafetería");
    }

    public double getDistanceKm() { return distanceKm; }
    public boolean isWithinGeofence() { return isWithinGeofence; }
    public boolean isSimulated() { return isSimulated; }
    public String getLocationName() { return locationName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GeofenceResult that = (GeofenceResult) o;
        return Double.compare(that.distanceKm, distanceKm) == 0 &&
                isWithinGeofence == that.isWithinGeofence &&
                isSimulated == that.isSimulated &&
                Objects.equals(locationName, that.locationName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(distanceKm, isWithinGeofence, isSimulated, locationName);
    }
}
