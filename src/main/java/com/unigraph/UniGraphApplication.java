package com.unigraph;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class UniGraphApplication {

    public static void main(String[] args) {

        SpringApplication.run(UniGraphApplication.class, args);
    }
}