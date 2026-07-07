package com.unigraph.service.service;

public class GeoResult {
    private final String region;
    private final Double lat;
    private final Double lon;

    public GeoResult(String region, Double lat, Double lon) {
        this.region = region;
        this.lat    = lat;
        this.lon    = lon;
    }

    public String getRegion() { return region; }
    public Double getLat()    { return lat; }
    public Double getLon()    { return lon; }
}