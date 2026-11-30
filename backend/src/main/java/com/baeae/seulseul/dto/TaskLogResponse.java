package com.baeae.seulseul.dto;

import com.baeae.seulseul.entity.TaskLog;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class TaskLogResponse {

    private final Long id;
    private final LocalDate doneDate;
    private final String memo;
    private final LocalDateTime createdAt;

    private TaskLogResponse(TaskLog taskLog) {
        this.id = taskLog.getId();
        this.doneDate = taskLog.getDoneDate();
        this.memo = taskLog.getMemo();
        this.createdAt = taskLog.getCreatedAt();
    }

    public static TaskLogResponse from(TaskLog taskLog) {
        return new TaskLogResponse(taskLog);
    }

}
