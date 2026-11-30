package com.baeae.seulseul.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 주기 바꾸기 요청
@Getter
@NoArgsConstructor
public class IntervalChangeRequest {

    @NotNull
    @Positive
    private Integer intervalDays;

}
