package com.travelready.service;

import java.util.Map;

public final class TravelValidationException extends Exception {
    private static final long serialVersionUID = 1L;

    private final Map<String, String> fieldErrors;

    public TravelValidationException(Map<String, String> fieldErrors) {
        super("여행 입력값을 확인해 주세요.");
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
