package com.travelready.service;

public final class ChecklistValidationException extends Exception {
    private static final long serialVersionUID = 1L;

    public ChecklistValidationException(String message) {
        super(message);
    }
}
