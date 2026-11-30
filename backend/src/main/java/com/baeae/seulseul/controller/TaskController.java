package com.baeae.seulseul.controller;

import com.baeae.seulseul.dto.IntervalChangeRequest;
import com.baeae.seulseul.dto.TaskCreateRequest;
import com.baeae.seulseul.service.IntervalSuggestService;
import com.baeae.seulseul.service.TaskService;
import com.baeae.seulseul.service.TodayPickService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final TodayPickService todayPickService;
    private final IntervalSuggestService intervalSuggestService;

    //등록
    @PostMapping
    public ResponseEntity<?> create(@AuthenticationPrincipal Long memberId, @Valid @RequestBody TaskCreateRequest request) {

        return new ResponseEntity<>(taskService.create(memberId, request), HttpStatus.CREATED);
    }

    //조회
    @GetMapping("/{taskId}")
    public ResponseEntity<?> get(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId) {

        return new ResponseEntity<>(taskService.get(memberId, taskId), HttpStatus.OK);
    }

    //홈화면
    @GetMapping("/home")
    public ResponseEntity<?> home(@AuthenticationPrincipal Long memberId) {

        return new ResponseEntity<>(taskService.home(memberId), HttpStatus.OK);
    }

    @GetMapping("/today-picks")
    public ResponseEntity<?> todayPicks(@AuthenticationPrincipal Long memberId) {
        return new ResponseEntity<>(todayPickService.getTodayPicks(memberId), HttpStatus.OK);
    }

    //완료
    @PostMapping("/{taskId}/completion")
    public ResponseEntity<?> complete(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId) {
        return new ResponseEntity<>(taskService.complete(memberId, taskId), HttpStatus.OK);
    }

    //완료취소
    @DeleteMapping("/{taskId}/completion")
    public ResponseEntity<?> cancelComplete(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId) {
        return new ResponseEntity<>(taskService.cancelComplete(memberId, taskId), HttpStatus.OK);
    }

    //주기 제안 조회
    @GetMapping("/{taskId}/interval-suggestion")
    public ResponseEntity<?> intervalSuggestion(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId) {
        return new ResponseEntity<>(intervalSuggestService.getSuggestion(memberId, taskId), HttpStatus.OK);
    }

    //주기 바꾸기
    @PatchMapping("/{taskId}/interval")
    public ResponseEntity<?> changeInterval(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId,
                                            @Valid @RequestBody IntervalChangeRequest request) {
        return new ResponseEntity<>(intervalSuggestService.changeInterval(memberId, taskId, request), HttpStatus.OK);
    }

}
