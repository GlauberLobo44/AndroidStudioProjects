package com.example.mapapp;

import android.location.Location;

public class Waypoint {
    private long id;
    private long trilhaId;
    private double latitude, longitude, altitude;

    public Waypoint() {
        this.id = 0;
        this.latitude = 0.0;
        this.longitude = 0.0;
        this.altitude = 0.0;
    }

    public Waypoint(Location location, long trilhaId) {
        this.id = 0;
        this.trilhaId = trilhaId;
        this.latitude = location.getLatitude();
        this.longitude = location.getLongitude();
        this.altitude = location.getAltitude();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getTrilhaId() { return trilhaId; }
    public void setTrilhaId(long trilhaId) { this.trilhaId = trilhaId; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getAltitude() { return altitude; }
    public void setAltitude(double altitude) { this.altitude = altitude; }
}

