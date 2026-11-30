package com.baeae.seulseul.dto;

import com.baeae.seulseul.entity.TaskLog;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 기록 하나 응답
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

    // TaskLog 엔티티 → 응답 DTO 변환
    public static TaskLogResponse from(TaskLog taskLog) {
        return new TaskLogResponse(taskLog);
    }

}
