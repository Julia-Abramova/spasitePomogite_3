package org.example.service;

public class MissionNotFoundException extends RuntimeException {

    public MissionNotFoundException(Long id) {
        super("Миссия не найдена: " + id);
    }
}
