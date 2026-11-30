package com.baeae.seulseul.entity;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class TaskTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Test
    @DisplayName("반복하는 일: 마지막 한 날 + 주기")
    void repeatNextDate() {
        // 11/18에 마지막으로 청소, 7일마다
        Task task = Task.createRepeat(null, null, "화장실 청소", null, 7, LocalDate.of(2026, 11, 18));
        printTask(task);

        assertEquals(LocalDate.of(2026, 11, 25), task.nextDate(TODAY));
        assertEquals(-3, task.daysLeft(TODAY));
        assertEquals(TaskStatus.LATE, task.status(TODAY));
    }

    @Test
    @DisplayName("반복하는 일: 기록 없으면 오늘")
    void repeatNoRecordIsToday() {
        // 마지막으로 한 날 없음
        Task task = Task.createRepeat(null, null, "화장실 청소", null, 7, null);
        printTask(task);

        assertEquals(TODAY, task.nextDate(TODAY));
        assertEquals(TaskStatus.TODAY, task.status(TODAY));
    }

    @Test
    @DisplayName("할 일: 마감 경계값 (오늘/어제/3일 뒤/4일 뒤)")
    void onceStatusBoundary() {
        Task dueToday = Task.createOnce(null, null, "마감 오늘", null, TODAY);
        Task dueYesterday = Task.createOnce(null, null, "마감 어제", null, TODAY.minusDays(1));
        Task dueIn3Days = Task.createOnce(null, null, "마감 3일 뒤", null, TODAY.plusDays(3));
        Task dueIn4Days = Task.createOnce(null, null, "마감 4일 뒤", null, TODAY.plusDays(4));
        printTask(dueToday);
        printTask(dueYesterday);
        printTask(dueIn3Days);
        printTask(dueIn4Days);

        assertEquals(TaskStatus.TODAY, dueToday.status(TODAY));
        assertEquals(TaskStatus.LATE, dueYesterday.status(TODAY));
        assertEquals(TaskStatus.SOON, dueIn3Days.status(TODAY));
        assertEquals(TaskStatus.RELAXED, dueIn4Days.status(TODAY));
    }

    @Test
    @DisplayName("챙길 날: 매년, 올해 지났으면 내년")
    void dayYearlyPassedNextYear() {
        Task task = Task.createDay(null, null, "생일", null, LocalDate.of(2026, 3, 5), true, null);
        printTask(task);

        assertEquals(LocalDate.of(2027, 3, 5), task.nextDate(TODAY));
    }

    @Test
    @DisplayName("챙길 날: 미리 챙길 일수 안이면 슬슬")
    void dayRemindBeforeIsSoon() {
        Task task = Task.createDay(null, null, "엄마 생일", null, LocalDate.of(2026, 12, 5), true, 7);
        printTask(task);

        assertEquals(7, task.daysLeft(TODAY));
        assertEquals(TaskStatus.SOON, task.status(TODAY));
    }

    @Test
    @DisplayName("챙길 날: 2월 29일은 평년에 2월 28일")
    void dayLeapDayOnCommonYear() {
        Task task = Task.createDay(null, null, "윤년 생일", null, LocalDate.of(2000, 2, 29), true, null);
        printTask(task);

        assertEquals(LocalDate.of(2027, 2, 28), task.nextDate(TODAY));
    }

    @Test
    @DisplayName("챙길 날: 한 번이면 그 날 그대로")
    void dayOnceSameDate() {
        Task task = Task.createDay(null, null, "친구 결혼식", null, LocalDate.of(2026, 12, 5), false, null);
        printTask(task);

        assertEquals(LocalDate.of(2026, 12, 5), task.nextDate(TODAY));
    }

    //로그
    private void printTask(Task task) {
        log.info("[{}] {} → 다음 날짜 = {}, 남은 일수 = {}, 상태 = {}",
                task.getType(), task.getTitle(),
                task.nextDate(TODAY), task.daysLeft(TODAY), task.status(TODAY));
    }
}
