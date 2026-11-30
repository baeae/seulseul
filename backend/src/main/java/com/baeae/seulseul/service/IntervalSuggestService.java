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

    private static final int MIN_LOGS = 4;
    private static final int MAX_LOGS = 6;
    private static final double THRESHOLD = 0.2;

    private final TaskRepository taskRepository;
    private final TaskLogRepository taskLogRepository;

    //주기 제안 조회
    @Transactional(readOnly = true)
    public IntervalSuggestionResponse getSuggestion(Long memberId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BasicException(ErrorCode.TASK_NOT_FOUND));
        task.checkOwner(memberId);
        if (task.getType() != TaskType.REPEAT) throw new BasicException(ErrorCode.ONLY_REPEAT_CAN_LOG);

        List<LocalDate> doneDates = new ArrayList<>();
        for (TaskLog taskLog : taskLogRepository.findTop6ByTaskIdOrderByDoneDateDesc(taskId)) {
            doneDates.add(taskLog.getDoneDate());
        }

        return new IntervalSuggestionResponse(
                task.getIntervalDays(),
                average(doneDates),
                suggest(task.getIntervalDays(), doneDates));
    }

    //주기 바꾸기
    @Transactional
    public TaskResponse changeInterval(Long memberId, Long taskId, IntervalChangeRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BasicException(ErrorCode.TASK_NOT_FOUND));
        task.checkOwner(memberId);
        task.changeInterval(request.getIntervalDays());

        return TaskResponse.from(task);
    }

    //제안 주기 계산
    public Integer suggest(int intervalDays, List<LocalDate> doneDates) {
        Double average = average(doneDates);
        if (average == null) return null;

        double diffRatio = Math.abs(average - intervalDays) / intervalDays;
        if (diffRatio < THRESHOLD) return null;

        int suggested = (int) Math.round(average);
        if (suggested == intervalDays) return null;
        return suggested;
    }

    //평균 간격
    private Double average(List<LocalDate> doneDates) {
        if (doneDates.size() < MIN_LOGS) return null;

        List<LocalDate> recent = doneDates.subList(0, Math.min(doneDates.size(), MAX_LOGS));
        long sum = 0;
        for (int i = 0; i < recent.size() - 1; i++) {
            sum += ChronoUnit.DAYS.between(recent.get(i + 1), recent.get(i));
        }
        return (double) sum / (recent.size() - 1);
    }

}
