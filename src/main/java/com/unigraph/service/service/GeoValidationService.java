package com.unigraph.service.service;

import com.unigraph.service.service.GeoResult;

public interface GeoValidationService {
    GeoResult validateAndExtract(String cityName);
}