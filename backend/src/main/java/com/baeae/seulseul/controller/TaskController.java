package com.baeae.seulseul.controller;

import com.baeae.seulseul.dto.TaskCreateRequest;
import com.baeae.seulseul.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    //등록
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody TaskCreateRequest request) {

        return new ResponseEntity<>(taskService.create(request), HttpStatus.CREATED);
    }

    //조회
    @GetMapping("/{taskId}")
    public ResponseEntity<?> get(@PathVariable Long taskId) {

        return new ResponseEntity<>(taskService.get(taskId), HttpStatus.OK);
    }

    //홈화면
    @GetMapping("/home")
    public ResponseEntity<?> home() {

        return new ResponseEntity<>(taskService.home(), HttpStatus.OK);
    }

    //완료
    @PostMapping("/{taskId}/completion")
    public ResponseEntity<?> complete(@PathVariable Long taskId) {
        return new ResponseEntity<>(taskService.complete(taskId), HttpStatus.OK);
    }

    //완료취소
    @DeleteMapping("/{taskId}/completion")
    public ResponseEntity<?> cancelComplete(@PathVariable Long taskId) {
        return new ResponseEntity<>(taskService.cancelComplete(taskId), HttpStatus.OK);
    }

}
