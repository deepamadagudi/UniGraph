package com.unigraph.exception;

public class InvalidCityException extends RuntimeException {
    public InvalidCityException(String city) {
        super("Invalid city provided: " + city);
    }
}