package com.example.cityconnect;

public class TouristPlace {
    private String name;
    private String photo;
    private String information;
    private double latitude;
    private double longitude;

    public TouristPlace(String name, String photo, String information, double latitude, double longitude) {
        this.name = name;
        this.photo = photo;
        this.information = information;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public String getPhoto() {
        return photo;
    }

    public String getInformation() {
        return information;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return name;
    }
}
