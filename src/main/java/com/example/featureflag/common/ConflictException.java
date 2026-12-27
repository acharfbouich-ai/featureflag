package com.example.featureflag.common;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }


}
