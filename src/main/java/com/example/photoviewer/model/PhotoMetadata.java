package com.example.photoviewer.model;

public class PhotoMetadata {
    private String filePath;
    private double latitude;
    private double longitude;

    // Jackson needs a no-arg constructor
    public PhotoMetadata() {}

    public PhotoMetadata(String filePath, double latitude, double longitude) {
        this.filePath = filePath;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}
