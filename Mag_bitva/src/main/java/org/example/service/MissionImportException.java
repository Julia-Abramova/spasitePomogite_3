package org.example.service;

public class MissionImportException extends RuntimeException {

    public MissionImportException(String message) {
        super(message);
    }

    public MissionImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
