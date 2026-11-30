package com.baeae.seulseul.controller;

import com.baeae.seulseul.dto.TaskLogCreateRequest;
import com.baeae.seulseul.service.TaskLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "기록", description = "반복하는 일의 \"방금 했어\" 기록")
@RestController
@RequestMapping("/api/tasks/{taskId}/logs")
@RequiredArgsConstructor
public class TaskLogController {

    private final TaskLogService taskLogService;

    @Operation(summary = "방금 했어 (기록 추가)",
            description = "반복하는 일만 가능. 미래 날짜는 400, 같은 날 중복은 409. 마지막으로 한 날이 더 늦은 날짜로 갱신돼요")
    @PostMapping
    public ResponseEntity<?> create(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId,
                                    @Valid @RequestBody TaskLogCreateRequest request) {

        return new ResponseEntity<>(taskLogService.create(memberId, taskId, request), HttpStatus.CREATED);
    }

    @Operation(summary = "기록 삭제", description = "삭제하면 마지막으로 한 날이 남은 기록 중 가장 늦은 날짜로 다시 맞춰져요")
    @DeleteMapping("/{logId}")
    public ResponseEntity<?> delete(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId, @PathVariable Long logId) {
        return new ResponseEntity<>(taskLogService.delete(memberId, taskId, logId), HttpStatus.OK);
    }

    @Operation(summary = "기록 이력", description = "최신순, 10개씩 페이징 (page는 0부터)")
    @GetMapping
    public ResponseEntity<?> getLogs(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId, @RequestParam(defaultValue = "0") int page) {
        return new ResponseEntity<>(taskLogService.getLogs(memberId, taskId, page), HttpStatus.OK);
    }

}
