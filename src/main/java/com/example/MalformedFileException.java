package com.example;

public class MalformedFileException extends RuntimeException {

    public MalformedFileException(String message) {
        super(message);
    }
}