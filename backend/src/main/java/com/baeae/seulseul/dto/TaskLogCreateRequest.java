package com.baeae.seulseul.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class TaskLogCreateRequest {

    @NotNull
    private LocalDate doneDate;

    @Size(max = 255)
    private String memo;

}
