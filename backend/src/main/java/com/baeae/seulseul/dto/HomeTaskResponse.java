package com.baeae.seulseul.dto;

import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.entity.TaskStatus;
import com.baeae.seulseul.entity.TaskType;
import lombok.Getter;

import java.time.LocalDate;

// 홈 화면 카드 하나
@Getter
public class HomeTaskResponse {

    private final Long id;
    private final TaskType type;
    private final String title;

    // 오늘 기준으로 계산한 값 (DB에 없음)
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

    // Task 엔티티 + 오늘 → 홈 카드 DTO 변환
    public static HomeTaskResponse from(Task task, LocalDate today) {
        return new HomeTaskResponse(task, today);
    }

}
