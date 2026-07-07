package com.unigraph.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        // How long to wait while CONNECTING to the external server (3 seconds)
        factory.setConnectTimeout(3000);

        // How long to wait for the external server to SEND BACK data (5 seconds)
        factory.setReadTimeout(5000);

        return new RestTemplate(factory);
    }
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}