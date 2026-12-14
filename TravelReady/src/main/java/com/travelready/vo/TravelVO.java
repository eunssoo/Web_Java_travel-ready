package com.travelready.vo;

import java.time.LocalDate;

public final class TravelVO {
    private final long travelNo;
    private final String title;
    private final String destination;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final TravelType travelType;

    public TravelVO(long travelNo, String title, String destination, LocalDate startDate,
            LocalDate endDate, TravelType travelType) {
        this.travelNo = travelNo;
        this.title = title;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.travelType = travelType;
    }

    public long getTravelNo() {
        return travelNo;
    }

    public String getTitle() {
        return title;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public TravelType getTravelType() {
        return travelType;
    }
}
