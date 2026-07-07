package com.unigraph.service.service;


import org.springframework.http.HttpHeaders;

public interface RestApiService {

    String get(String url);

    String get(String url, HttpHeaders headers);

}