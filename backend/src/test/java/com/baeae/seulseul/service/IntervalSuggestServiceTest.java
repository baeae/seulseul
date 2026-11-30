package com.baeae.seulseul.service;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class IntervalSuggestServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    private final IntervalSuggestService service = new IntervalSuggestService(null, null);

    @Test
    @DisplayName("주기 제안: 설정 7일, 간격 9·9·10·8·9 → 9일 제안")
    void suggestNineDays() {
        List<LocalDate> doneDates = datesFromGaps(9, 9, 10, 8, 9);

        Integer suggested = service.suggest(7, doneDates);
        log.info("기록 = {} → 제안 = {}", doneDates, suggested);

        assertEquals(9, suggested);
    }

    @Test
    @DisplayName("주기 제안 없음: 기록이 3개뿐")
    void noSuggestionWhenFewLogs() {
        List<LocalDate> doneDates = datesFromGaps(10, 10);

        assertNull(service.suggest(7, doneDates));
    }

    @Test
    @DisplayName("주기 제안 없음: 차이가 20% 미만")
    void noSuggestionWhenSmallDiff() {
        List<LocalDate> doneDates = datesFromGaps(8, 8, 8);

        assertNull(service.suggest(7, doneDates));
    }

    @Test
    @DisplayName("주기 제안: 실제로 더 자주 하면 더 짧은 주기도 제안")
    void suggestShorterInterval() {
        List<LocalDate> doneDates = datesFromGaps(5, 5, 5, 5);

        assertEquals(5, service.suggest(7, doneDates));
    }


    private List<LocalDate> datesFromGaps(int... gaps) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate date = TODAY;
        dates.add(date);
        for (int gap : gaps) {
            date = date.minusDays(gap);
            dates.add(date);
        }
        return dates;
    }
}
