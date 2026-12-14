package com.travelready.vo;

public enum TravelType {
    DOMESTIC("국내여행"),
    OVERSEAS("해외여행");

    private final String label;

    TravelType(String label) {
        this.label = label;
    }

    public String getCode() {
        return name();
    }

    public String getLabel() {
        return label;
    }
}
