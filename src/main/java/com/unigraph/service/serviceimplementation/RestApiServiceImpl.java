package com.unigraph.service.serviceimplementation;

import com.unigraph.service.service.RestApiService;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class RestApiServiceImpl implements RestApiService {

    private final RestTemplate restTemplate;

    public RestApiServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public String get(String url) {
        return restTemplate.getForObject(url, String.class);
    }


//    public String get(String url, org.springframework.http.HttpHeaders headers) {
//        return "";
//    }

    @Override
    public String get(String url, HttpHeaders headers) {

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        String.class);

        return response.getBody();
    }
}// diffirence rest templete and webclient
