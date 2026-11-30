package com.baeae.seulseul.controller;

import com.baeae.seulseul.dto.TaskLogCreateRequest;
import com.baeae.seulseul.service.TaskLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks/{taskId}/logs")
@RequiredArgsConstructor
public class TaskLogController {

    private final TaskLogService taskLogService;

    @PostMapping
    public ResponseEntity<?> create(@PathVariable Long taskId,
                                    @Valid @RequestBody TaskLogCreateRequest request) {

        return new ResponseEntity<>(taskLogService.create(taskId, request), HttpStatus.CREATED);
    }

    @DeleteMapping("/{logId}")
    public ResponseEntity<?> delete(@PathVariable Long taskId, @PathVariable Long logId) {
        return  new ResponseEntity<>(taskLogService.delete(taskId, logId), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getLogs(@PathVariable Long taskId, @RequestParam(defaultValue = "0") int page) {
        return new ResponseEntity<>(taskLogService.getLogs(taskId, page), HttpStatus.OK);
    }

}



