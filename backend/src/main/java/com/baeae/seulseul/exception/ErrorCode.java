package com.baeae.seulseul.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 400 입력값 오류
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "Invalid Input", "입력값을 확인하세요."),
    DUE_DATE_REQUIRED(HttpStatus.BAD_REQUEST, "Due Date Required", "할 일은 마감일이 필요해요."),
    INTERVAL_REQUIRED(HttpStatus.BAD_REQUEST, "Interval Required", "반복하는 일은 주기가 필요해요."),
    EVENT_DATE_REQUIRED(HttpStatus.BAD_REQUEST, "Event Date Required", "챙길 날은 날짜가 필요해요."),
    YEARLY_REQUIRED(HttpStatus.BAD_REQUEST, "Yearly Required", "챙길 날은 매년 반복 여부가 필요해요."),
    ONLY_ONCE_CAN_COMPLETE(HttpStatus.BAD_REQUEST, "Only Once Can Complete", "할 일만 완료할 수 있어요."),

    // 404 없는 데이터
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "Member Not Found", "회원을 찾을 수 없어요."),
    TASK_NOT_FOUND(HttpStatus.NOT_FOUND, "Task Not Found", "할 일을 찾을 수 없어요.");

    private final HttpStatus httpStatus;
    private final String title;
    private final String message;
}
