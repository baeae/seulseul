package com.baeae.seulseul.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// "방금 했어" 기록 추가 요청
@Getter
@NoArgsConstructor
public class TaskLogCreateRequest {

    // 한 날 (오늘 / 어제 / 직접 고른 날짜는 화면에서 정해서 보냄)
    @NotNull
    private LocalDate doneDate;

    @Size(max = 255)
    private String memo;

}
