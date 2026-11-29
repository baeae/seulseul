package com.baeae.seulseul.dto;

import com.baeae.seulseul.entity.TaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class TaskCreateRequest {

    // 공통
    @NotNull
    private TaskType type;

    @NotBlank
    @Size(max = 100)
    private String title;

    @Size(max = 255)
    private String memo;

    // ONCE(할 일)
    private LocalDate dueDate;

    // REPEAT(반복하는 일)
    @Positive
    private Integer intervalDays;

    private LocalDate lastDoneDate;

    // DAY(챙길 날)
    private LocalDate eventDate;

    private Boolean yearly;

    @PositiveOrZero
    private Integer remindBeforeDays;

}
