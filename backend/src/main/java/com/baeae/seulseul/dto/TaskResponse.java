package com.baeae.seulseul.dto;

import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.entity.TaskType;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class TaskResponse {

    // 공통
    private final Long id;
    private final TaskType type;
    private final String title;
    private final String memo;

    // ONCE(할 일)
    private final LocalDate dueDate;
    private final LocalDateTime completedAt;

    // REPEAT(반복하는 일)
    private final Integer intervalDays;
    private final LocalDate lastDoneDate;

    // DAY(챙길 날)
    private final LocalDate eventDate;
    private final Boolean yearly;
    private final Integer remindBeforeDays;

    private final LocalDateTime createdAt;

    private TaskResponse(Task task) {
        this.id = task.getId();
        this.type = task.getType();
        this.title = task.getTitle();
        this.memo = task.getMemo();
        this.dueDate = task.getDueDate();
        this.completedAt = task.getCompletedAt();
        this.intervalDays = task.getIntervalDays();
        this.lastDoneDate = task.getLastDoneDate();
        this.eventDate = task.getEventDate();
        this.yearly = task.getYearly();
        this.remindBeforeDays = task.getRemindBeforeDays();
        this.createdAt = task.getCreatedAt();
    }

    // Task 엔티티 → 응답 DTO 변환
    public static TaskResponse from(Task task) {
        return new TaskResponse(task);
    }

}
