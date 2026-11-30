package com.baeae.seulseul.service;

import com.baeae.seulseul.dto.IntervalChangeRequest;
import com.baeae.seulseul.dto.IntervalSuggestionResponse;
import com.baeae.seulseul.dto.TaskResponse;
import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.entity.TaskLog;
import com.baeae.seulseul.entity.TaskType;
import com.baeae.seulseul.exception.BasicException;
import com.baeae.seulseul.exception.ErrorCode;
import com.baeae.seulseul.repository.TaskLogRepository;
import com.baeae.seulseul.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IntervalSuggestService {

    private static final int MIN_LOGS = 4;          // 기록 4개 이상(간격 3개 이상)이어야 제안
    private static final int MAX_LOGS = 6;          // 최근 기록 6개(간격 5개)까지만 봄
    private static final double THRESHOLD = 0.2;    // 설정 주기와 20% 이상 차이 나면 제안

    private final TaskRepository taskRepository;
    private final TaskLogRepository taskLogRepository;

    //주기 제안 조회
    @Transactional(readOnly = true)
    public IntervalSuggestionResponse getSuggestion(Long memberId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BasicException(ErrorCode.TASK_NOT_FOUND));
        task.checkOwner(memberId);
        if (task.getType() != TaskType.REPEAT) throw new BasicException(ErrorCode.ONLY_REPEAT_CAN_LOG);

        // 최근 기록 6개 → 날짜만 (최신순)
        List<LocalDate> doneDates = new ArrayList<>();
        for (TaskLog taskLog : taskLogRepository.findTop6ByTaskIdOrderByDoneDateDesc(taskId)) {
            doneDates.add(taskLog.getDoneDate());
        }

        return new IntervalSuggestionResponse(
                task.getIntervalDays(),
                average(doneDates),
                suggest(task.getIntervalDays(), doneDates));
    }

    //주기 바꾸기 (기록은 그대로)
    @Transactional
    public TaskResponse changeInterval(Long memberId, Long taskId, IntervalChangeRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BasicException(ErrorCode.TASK_NOT_FOUND));
        task.checkOwner(memberId);
        task.changeInterval(request.getIntervalDays());

        return TaskResponse.from(task);
    }

    // 제안 주기 계산 (DB 없이 날짜 리스트만 받아서 계산 → 단위 테스트 대상)
    // doneDates는 최신순. 제안하지 않으면 null
    public Integer suggest(int intervalDays, List<LocalDate> doneDates) {
        Double average = average(doneDates);
        if (average == null) return null;

        // 평균이 설정보다 길든 짧든 차이의 크기만 봄
        double diffRatio = Math.abs(average - intervalDays) / intervalDays;
        if (diffRatio < THRESHOLD) return null;

        int suggested = (int) Math.round(average);
        if (suggested == intervalDays) return null; // 반올림하면 같아지는 경우
        return suggested;
    }

    // 최근 간격(최대 5개)의 평균. 기록이 MIN_LOGS보다 적으면 null
    private Double average(List<LocalDate> doneDates) {
        if (doneDates.size() < MIN_LOGS) return null;

        List<LocalDate> recent = doneDates.subList(0, Math.min(doneDates.size(), MAX_LOGS));
        long sum = 0;
        for (int i = 0; i < recent.size() - 1; i++) {
            // 최신순이라 [i+1]이 더 이른 날 → between(이른 날, 늦은 날) = 양수
            sum += ChronoUnit.DAYS.between(recent.get(i + 1), recent.get(i));
        }
        return (double) sum / (recent.size() - 1);
    }

}
