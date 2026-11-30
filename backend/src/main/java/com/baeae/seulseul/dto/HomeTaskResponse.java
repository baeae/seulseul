package com.baeae.seulseul.dto;

import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.entity.TaskStatus;
import com.baeae.seulseul.entity.TaskType;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class HomeTaskResponse {

    private final Long id;
    private final TaskType type;
    private final String title;

    private final LocalDate nextDate;
    private final long daysLeft;
    private final TaskStatus status;

    private HomeTaskResponse(Task task, LocalDate today) {
        this.id = task.getId();
        this.type = task.getType();
        this.title = task.getTitle();
        this.nextDate = task.nextDate(today);
        this.daysLeft = task.daysLeft(today);
        this.status = task.status(today);
    }

    public static HomeTaskResponse from(Task task, LocalDate today) {
        return new HomeTaskResponse(task, today);
    }

}
