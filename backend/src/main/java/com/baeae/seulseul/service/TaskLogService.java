package com.baeae.seulseul.service;

import com.baeae.seulseul.dto.TaskLogCreateRequest;
import com.baeae.seulseul.dto.TaskLogResponse;
import com.baeae.seulseul.dto.TaskResponse;
import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.entity.TaskLog;
import com.baeae.seulseul.exception.BasicException;
import com.baeae.seulseul.exception.ErrorCode;
import com.baeae.seulseul.repository.TaskLogRepository;
import com.baeae.seulseul.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class TaskLogService {
    private final TaskRepository taskRepository;
    private final TaskLogRepository taskLogRepository;
    private final Clock clock;

    private static final int PAGE_SIZE = 10;

    @Transactional
    public TaskLogResponse create(Long memberId, Long taskId, TaskLogCreateRequest request){
        Task task = taskRepository.findById(taskId).orElseThrow(()->new BasicException(ErrorCode.TASK_NOT_FOUND));
        task.checkOwner(memberId);
        LocalDate today = LocalDate.now(clock);
        LocalDate doneDate = request.getDoneDate();
        if (doneDate.isAfter(today)) throw new BasicException(ErrorCode.FUTURE_DATE_NOT_ALLOWED);

        task.recordDone(doneDate);

        TaskLog saved = taskLogRepository.save(new TaskLog(task, doneDate, request.getMemo()));

        return TaskLogResponse.from(saved);
    }

    //기록삭제
    @Transactional
    public TaskResponse delete(Long memberId, Long taskId, Long logId) {
        TaskLog taskLog = taskLogRepository.findByIdAndTaskId(logId, taskId)
                .orElseThrow(()->new BasicException(ErrorCode.LOG_NOT_FOUND));
        taskLog.getTask().checkOwner(memberId);

        Task task = taskLog.getTask();
        taskLogRepository.delete(taskLog);

        LocalDate latest = taskLogRepository.findTopByTaskIdOrderByDoneDateDesc(taskId)
                .map(TaskLog::getDoneDate)
                .orElse(null);
        task.resetLastDoneDate(latest);

        return TaskResponse.from(task);
    }

    //기록이력
    @Transactional(readOnly = true)
    public PagedModel<TaskLogResponse> getLogs(Long memberId, Long taskId, int page) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BasicException(ErrorCode.TASK_NOT_FOUND));
        task.checkOwner(memberId);

        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.Direction.DESC, "doneDate");

        Page<TaskLog> logs = taskLogRepository.findByTaskId(taskId, pageable);

        return new PagedModel<>(logs.map(TaskLogResponse::from));
    }

}
