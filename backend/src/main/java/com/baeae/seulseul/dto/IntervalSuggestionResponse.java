package com.baeae.seulseul.dto;

import lombok.Getter;

@Getter
public class IntervalSuggestionResponse {

    private final int currentInterval;
    private final Double averageInterval;
    private final Integer suggestedInterval;

    public IntervalSuggestionResponse(int currentInterval, Double averageInterval, Integer suggestedInterval) {
        this.currentInterval = currentInterval;
        this.averageInterval = averageInterval;
        this.suggestedInterval = suggestedInterval;
    }

}
