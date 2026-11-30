package com.baeae.seulseul.service;

import com.baeae.seulseul.entity.Task;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class TodayPickServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    // pick()은 Repository·Clock을 안 써서 null로 만들어도 됨 (DB 없이 로직만 테스트)
    private final TodayPickService service = new TodayPickService(null, null);

    @Test
    @DisplayName("오늘의 몫: 늦은 비율이 큰 청소가 엔진오일보다 먼저")
    void repeatLateRatioOrder() {
        // 둘 다 3일 늦음. 청소 3/7 = 0.43, 엔진오일 3/180 = 0.017
        Task engineOil = Task.createRepeat(null, null, "엔진오일", null, 180, TODAY.minusDays(183));
        Task cleaning = Task.createRepeat(null, null, "화장실 청소", null, 7, TODAY.minusDays(10));

        // 일부러 엔진오일을 먼저 넣음 (넣은 순서대로 나오면 안 되니까)
        List<Task> picks = service.pick(List.of(engineOil, cleaning), TODAY);
        printPicks(picks);

        assertEquals("화장실 청소", picks.get(0).getTitle());
        assertEquals("엔진오일", picks.get(1).getTitle());
    }

    @Test
    @DisplayName("오늘의 몫: 후보가 많아도 3개까지만")
    void maxThreePicks() {
        // 마감이 지났거나 오늘인 할 일 4개
        List<Task> tasks = List.of(
                Task.createOnce(null, null, "할 일1", null, TODAY.minusDays(1)),
                Task.createOnce(null, null, "할 일2", null, TODAY.minusDays(2)),
                Task.createOnce(null, null, "할 일3", null, TODAY.minusDays(3)),
                Task.createOnce(null, null, "할 일4", null, TODAY));

        List<Task> picks = service.pick(tasks, TODAY);
        printPicks(picks);

        assertEquals(3, picks.size());
        assertEquals("할 일3", picks.get(0).getTitle()); // 가장 많이 지난 것이 먼저
    }

    @Test
    @DisplayName("오늘의 몫: 오늘 차례인 반복하는 일도 포함, 늦은 것보다 뒤")
    void repeatDueTodayIncluded() {
        Task dueToday = Task.createRepeat(null, null, "분리수거", null, 3, null); // 기록 없음 → 오늘 차례
        Task late = Task.createRepeat(null, null, "화장실 청소", null, 7, TODAY.minusDays(10)); // 3일 늦음

        List<Task> picks = service.pick(List.of(dueToday, late), TODAY);
        printPicks(picks);

        assertEquals(2, picks.size());
        assertEquals("화장실 청소", picks.get(0).getTitle()); // 늦은 비율 0.43
        assertEquals("분리수거", picks.get(1).getTitle()); // 늦은 비율 0
    }

    // 고른 순서대로 로그 출력
    private void printPicks(List<Task> picks) {
        for (int i = 0; i < picks.size(); i++) {
            Task task = picks.get(i);
            log.info("{}번째: [{}] {} → 남은 일수 = {}", i + 1, task.getType(), task.getTitle(), task.daysLeft(TODAY));
        }
    }
}
