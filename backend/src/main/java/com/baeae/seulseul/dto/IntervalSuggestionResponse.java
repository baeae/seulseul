package com.baeae.seulseul.dto;

import lombok.Getter;

// 주기 제안 응답
// 기록이 모자라면 averageInterval = null, 제안하지 않으면 suggestedInterval = null
@Getter
public class IntervalSuggestionResponse {

    private final int currentInterval;      // 지금 설정한 주기
    private final Double averageInterval;   // 실제 평균 간격
    private final Integer suggestedInterval; // 제안 주기

    public IntervalSuggestionResponse(int currentInterval, Double averageInterval, Integer suggestedInterval) {
        this.currentInterval = currentInterval;
        this.averageInterval = averageInterval;
        this.suggestedInterval = suggestedInterval;
    }

}
