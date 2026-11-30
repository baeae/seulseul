package com.baeae.seulseul.service;

import com.baeae.seulseul.dto.HomeResponse;
import com.baeae.seulseul.dto.HomeTaskResponse;
import com.baeae.seulseul.dto.TaskCreateRequest;
import com.baeae.seulseul.dto.TaskResponse;
import com.baeae.seulseul.entity.Member;
import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.entity.TaskType;
import com.baeae.seulseul.exception.BasicException;
import com.baeae.seulseul.exception.ErrorCode;
import com.baeae.seulseul.repository.MemberRepository;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private static final int PAGE_SIZE = 10;

    private final TaskRepository taskRepository;
    private final MemberRepository memberRepository;

    private final Clock clock;

    //등록
    @Transactional
    public TaskResponse create(Long memberId, TaskCreateRequest request) {

        validate(request);// 검사

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BasicException(ErrorCode.MEMBER_NOT_FOUND)); //회원꺼내기

        Task task = toEntity(request, member);

        Task saved = taskRepository.save(task);

        return TaskResponse.from(saved);
    }

    //조회
    @Transactional(readOnly = true)
    public TaskResponse get(Long memberId, Long taskId) {

        Task task = taskRepository.findById(taskId).orElseThrow(() -> new BasicException(ErrorCode.TASK_NOT_FOUND));
        task.checkOwner(memberId);

        return TaskResponse.from(task);
    }

    //홈 화면
    @Transactional(readOnly = true)
    public HomeResponse home(Long memberId) {
        LocalDate today = LocalDate.now(clock);
        List<Task> tasks = taskRepository.findByMemberId(memberId);
        List<HomeTaskResponse> items = new ArrayList<>();

        //홈에 나올 것만 카드로 바꿔담기
        for (Task task : tasks) {
            if (task.isOnHome(today)) items.add(HomeTaskResponse.from(task, today));
        }

        items.sort(Comparator.comparingLong(HomeTaskResponse::getDaysLeft));

        HomeResponse response = new HomeResponse();
        for (HomeTaskResponse item : items) response.add(item);

        return response;

    }

    //완료
    @Transactional
    public TaskResponse complete(Long memberId, Long taskId) {
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new BasicException(ErrorCode.TASK_NOT_FOUND));
        task.checkOwner(memberId);
        task.complete(LocalDateTime.now(clock));

        return TaskResponse.from(task);
    }

    //완료 취소
    @Transactional
    public TaskResponse cancelComplete(Long memberId, Long taskId) {
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new BasicException(ErrorCode.TASK_NOT_FOUND));
        task.checkOwner(memberId);
        task.cancelComplete();

        return TaskResponse.from(task);
    }

    @Transactional(readOnly = true)
    public PagedModel<TaskResponse> search(Long memberId, String keyword, TaskType type, Long categoryId, int page) {
        String searchKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.Direction.DESC, "id");
        Page<Task> tasks = taskRepository.search(memberId, searchKeyword, type, categoryId, pageable);

        return new PagedModel<>(tasks.map(TaskResponse::from));
    }

    @Transactional(readOnly = true)
    public PagedModel<TaskResponse> getCompleted(Long memberId, int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.Direction.DESC, "completedAt");
        Page<Task> tasks = taskRepository.findByMemberIdAndCompletedAtIsNotNull(memberId, pageable);

        return new PagedModel<>(tasks.map(TaskResponse::from));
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
            case REPEAT ->
                    Task.createRepeat(member, null, request.getTitle(), request.getMemo(), request.getIntervalDays(), request.getLastDoneDate());
            case DAY ->
                    Task.createDay(member, null, request.getTitle(), request.getMemo(), request.getEventDate(), request.getYearly(), request.getRemindBeforeDays());
        };

    }


}
