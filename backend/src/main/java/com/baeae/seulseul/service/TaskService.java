package com.baeae.seulseul.service;

import com.baeae.seulseul.dto.TaskCreateRequest;
import com.baeae.seulseul.dto.TaskResponse;
import com.baeae.seulseul.entity.Member;
import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.exception.BasicException;
import com.baeae.seulseul.exception.ErrorCode;
import com.baeae.seulseul.repository.MemberRepository;
import com.baeae.seulseul.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private static final Long TEST_MEMBER_ID = 1L;

    private final TaskRepository taskRepository;
    private final MemberRepository memberRepository;

    //등록
    @Transactional
    public TaskResponse create(TaskCreateRequest request) {

        validate(request);// 검사

        Member member = memberRepository.findById(TEST_MEMBER_ID)
                .orElseThrow(() -> new BasicException(ErrorCode.MEMBER_NOT_FOUND)); //회원꺼내기

        Task task = toEntity(request, member);

        Task saved = taskRepository.save(task);

        return TaskResponse.from(saved);
    }

    //조회
    @Transactional(readOnly = true)
    public TaskResponse get(Long taskId) {

        Task task = taskRepository.findById(taskId).orElseThrow(()-> new BasicException(ErrorCode.TASK_NOT_FOUND));

        return TaskResponse.from(task);
    }

    private void validate(TaskCreateRequest request) {

        switch (request.getType()) {
            case ONCE -> {
                if (request.getDueDate() == null) {
                    throw new BasicException(ErrorCode.DUE_DATE_REQUIRED);
                }
            }
            case REPEAT -> {
                if (request.getIntervalDays() == null) {
                    throw new BasicException(ErrorCode.INTERVAL_REQUIRED);
                }
            }
            case DAY -> {
                if (request.getEventDate() == null) {
                    throw new BasicException(ErrorCode.EVENT_DATE_REQUIRED);
                } else if (request.getYearly() == null) {
                    throw new BasicException(ErrorCode.YEARLY_REQUIRED);
                }
            }
        }

    }

    private Task toEntity(TaskCreateRequest request, Member member) {

        return switch (request.getType()) {
            case ONCE -> Task.createOnce(member, null, request.getTitle(), request.getMemo(), request.getDueDate());
            case REPEAT -> Task.createRepeat(member, null, request.getTitle(), request.getMemo(), request.getIntervalDays(), request.getLastDoneDate());
            case DAY -> Task.createDay(member, null, request.getTitle(), request.getMemo(), request.getEventDate(), request.getYearly(), request.getRemindBeforeDays());
        };

    }


}
