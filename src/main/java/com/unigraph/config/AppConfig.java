package com.unigraph.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestTemplate;
import java.util.concurrent.Executor;

@Configuration
@EnableAsync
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

    @Bean
    public Executor asyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(10);       // max 10 threads
        executor.setQueueCapacity(25);     // queue:25 tasks
        executor.setThreadNamePrefix("enrichment-");  // visible in logs
        executor.initialize();
        return executor;
        //setcorepool
    }
}