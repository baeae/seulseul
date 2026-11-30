package com.baeae.seulseul.service;

import com.baeae.seulseul.dto.HomeTaskResponse;
import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.entity.TaskStatus;
import com.baeae.seulseul.entity.TaskType;
import com.baeae.seulseul.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TodayPickService {
    private static final int MAX_PICKS = 3;

    private final TaskRepository taskRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<HomeTaskResponse> getTodayPicks(Long memberId) {
        LocalDate today = LocalDate.now(clock);
        List<Task> tasks = taskRepository.findByMemberId(memberId);
        List<Task> onHome = new ArrayList<>();
        for (Task task : tasks) {
            if (task.isOnHome(today)) onHome.add(task);
        }
        List<Task> picks = pick(onHome, today);

        List<HomeTaskResponse> result = new ArrayList<>();
        for (Task task : picks) {
            result.add(HomeTaskResponse.from(task, today));
        }

        return result;
    }

    public List<Task> pick(List<Task> tasks, LocalDate today) {
        List<Task> picks = new ArrayList<>();

        //마감 지났거나 오늘 할일
        addUntilFull(picks, tasks.stream()
                .filter(t -> t.getType() == TaskType.ONCE && t.daysLeft(today) <= 0)
                .sorted(Comparator.comparingLong(t -> t.daysLeft(today)))
                .toList());

        //오늘 챙길 날
        addUntilFull(picks, tasks.stream()
                .filter(t -> t.getType() == TaskType.DAY && t.daysLeft(today) == 0)
                .toList());

        //늦었거나 오늘 차례인 반복하는 일 (기획서는 늦은 것만이지만, 오늘 차례도 포함하도록 보완)
        addUntilFull(picks, tasks.stream()
                .filter(t -> t.getType() == TaskType.REPEAT && t.daysLeft(today) <= 0)
                .sorted(Comparator.comparingDouble((Task t) -> t.lateRatio(today)).reversed())
                .toList());

        //슬슬할일
        addUntilFull(picks, tasks.stream()
                .filter(t -> t.status(today) == TaskStatus.SOON)
                .sorted(Comparator.comparingLong(t -> t.daysLeft(today)))
                .toList());

        return picks;
    }

    private void addUntilFull(List<Task> picks, List<Task> candidates) {
        for (Task task : candidates) {
            if (picks.size() >= MAX_PICKS) return;
            picks.add(task);
        }
    }


}
