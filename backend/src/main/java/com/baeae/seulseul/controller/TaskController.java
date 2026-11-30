package com.baeae.seulseul.controller;

import com.baeae.seulseul.dto.IntervalChangeRequest;
import com.baeae.seulseul.dto.TaskCreateRequest;
import com.baeae.seulseul.entity.TaskType;
import com.baeae.seulseul.service.IntervalSuggestService;
import com.baeae.seulseul.service.TaskService;
import com.baeae.seulseul.service.TodayPickService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "할 일", description = "등록, 조회, 목록, 홈, 오늘의 몫, 완료, 주기 제안")
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final TodayPickService todayPickService;
    private final IntervalSuggestService intervalSuggestService;

    //등록
    @Operation(summary = "등록", description = "종류(type)에 따라 필요한 항목이 달라요. 오른쪽 Examples에서 ONCE / REPEAT / DAY 예시를 고를 수 있어요")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            mediaType = "application/json",
            examples = {
                    @ExampleObject(name = "ONCE (할 일)",
                            value = "{\"type\": \"ONCE\", \"title\": \"발표 준비\", \"dueDate\": \"2026-12-03\"}"),
                    @ExampleObject(name = "REPEAT (반복하는 일)",
                            value = "{\"type\": \"REPEAT\", \"title\": \"화장실 청소\", \"intervalDays\": 7, \"lastDoneDate\": \"2026-11-18\"}"),
                    @ExampleObject(name = "DAY (챙길 날)",
                            value = "{\"type\": \"DAY\", \"title\": \"엄마 생일\", \"eventDate\": \"2026-12-10\", \"yearly\": true, \"remindBeforeDays\": 7}")
            }))
    @PostMapping
    public ResponseEntity<?> create(@AuthenticationPrincipal Long memberId, @Valid @RequestBody TaskCreateRequest request) {

        return new ResponseEntity<>(taskService.create(memberId, request), HttpStatus.CREATED);
    }

    @Operation(summary = "전체 목록", description = "제목 키워드, 종류, 카테고리로 검색 (모두 선택). 최근 등록순, 10개씩 페이징 (page는 0부터)")
    @GetMapping
    public ResponseEntity<?> search(@AuthenticationPrincipal Long memberId,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) TaskType type,
                                    @RequestParam(required = false) Long categoryId,
                                    @RequestParam(defaultValue = "0") int page) {
        return new ResponseEntity<>(taskService.search(memberId, keyword, type, categoryId, page), HttpStatus.OK);
    }

    @Operation(summary = "완료한 할 일 목록", description = "최근 완료순, 10개씩 페이징 (page는 0부터)")
    @GetMapping("/completed")
    public ResponseEntity<?> completed(@AuthenticationPrincipal Long memberId,
                                       @RequestParam(defaultValue = "0") int page) {
        return new ResponseEntity<>(taskService.getCompleted(memberId, page), HttpStatus.OK);
    }

    //조회
    @Operation(summary = "상세 조회", description = "내 할 일만 조회 가능 (남의 할 일은 403)")
    @GetMapping("/{taskId}")
    public ResponseEntity<?> get(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId) {

        return new ResponseEntity<>(taskService.get(memberId, taskId), HttpStatus.OK);
    }

    //홈화면
    @Operation(summary = "홈 목록", description = "내 할 일을 늦음 / 오늘 / 슬슬 / 여유로 묶고 남은 일수 순으로 정렬")
    @GetMapping("/home")
    public ResponseEntity<?> home(@AuthenticationPrincipal Long memberId) {

        return new ResponseEntity<>(taskService.home(memberId), HttpStatus.OK);
    }

    //오늘의 몫
    @Operation(summary = "오늘의 몫", description = "최대 3개: 마감 지난 할 일 → 오늘인 챙길 날 → 늦은 비율 큰 반복하는 일 → 슬슬")
    @GetMapping("/today-picks")
    public ResponseEntity<?> todayPicks(@AuthenticationPrincipal Long memberId) {
        return new ResponseEntity<>(todayPickService.getTodayPicks(memberId), HttpStatus.OK);
    }

    //완료
    @Operation(summary = "할 일 완료", description = "할 일(ONCE)만 가능. 완료하면 홈에서 빠져요")
    @PostMapping("/{taskId}/completion")
    public ResponseEntity<?> complete(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId) {
        return new ResponseEntity<>(taskService.complete(memberId, taskId), HttpStatus.OK);
    }

    //완료취소
    @Operation(summary = "할 일 완료 취소", description = "완료를 취소하면 다시 홈에 나타나요")
    @DeleteMapping("/{taskId}/completion")
    public ResponseEntity<?> cancelComplete(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId) {
        return new ResponseEntity<>(taskService.cancelComplete(memberId, taskId), HttpStatus.OK);
    }

    //주기 제안 조회
    @Operation(summary = "주기 제안 조회",
            description = "기록 4개 이상일 때 최근 간격(최대 5개) 평균이 설정 주기와 20% 이상 다르면 suggestedInterval에 제안 주기")
    @GetMapping("/{taskId}/interval-suggestion")
    public ResponseEntity<?> intervalSuggestion(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId) {
        return new ResponseEntity<>(intervalSuggestService.getSuggestion(memberId, taskId), HttpStatus.OK);
    }

    //주기 바꾸기
    @Operation(summary = "주기 바꾸기", description = "반복하는 일의 주기만 바뀌고 기록은 그대로예요")
    @PatchMapping("/{taskId}/interval")
    public ResponseEntity<?> changeInterval(@AuthenticationPrincipal Long memberId, @PathVariable Long taskId,
                                            @Valid @RequestBody IntervalChangeRequest request) {
        return new ResponseEntity<>(intervalSuggestService.changeInterval(memberId, taskId, request), HttpStatus.OK);
    }

}
