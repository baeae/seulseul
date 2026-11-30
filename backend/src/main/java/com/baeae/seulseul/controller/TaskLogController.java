package com.baeae.seulseul.controller;

import com.baeae.seulseul.dto.TaskLogCreateRequest;
import com.baeae.seulseul.service.TaskLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks/{taskId}/logs")
@RequiredArgsConstructor
public class TaskLogController {

    private final TaskLogService taskLogService;

    @PostMapping
    public ResponseEntity<?> create(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId,
                                    @Valid @RequestBody TaskLogCreateRequest request) {

        return new ResponseEntity<>(taskLogService.create(memberId, taskId, request), HttpStatus.CREATED);
    }

    @DeleteMapping("/{logId}")
    public ResponseEntity<?> delete(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId, @PathVariable Long logId) {
        return  new ResponseEntity<>(taskLogService.delete(memberId, taskId, logId), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getLogs(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId, @RequestParam(defaultValue = "0") int page) {
        return new ResponseEntity<>(taskLogService.getLogs(memberId, taskId, page), HttpStatus.OK);
    }

}



