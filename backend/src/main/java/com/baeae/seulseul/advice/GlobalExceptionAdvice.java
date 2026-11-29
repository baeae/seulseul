package com.baeae.seulseul.advice;

import com.baeae.seulseul.exception.BasicException;
import com.baeae.seulseul.exception.ErrorCode;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionAdvice {

    // Service에서 던진 BasicException (400, 404 ...)
    @ExceptionHandler(BasicException.class)
    public ProblemDetail handleBasicException(BasicException e) {
        return toProblemDetail(e.getErrorCode(), e.getErrorCode().getMessage());
    }

    // DTO의 @NotNull, @NotBlank, @Size 등 검사 실패 (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidException(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String detail = (fieldError != null)
                ? fieldError.getField() + ": " + fieldError.getDefaultMessage()
                : ErrorCode.INVALID_INPUT.getMessage();
        return toProblemDetail(ErrorCode.INVALID_INPUT, detail);
    }

    private ProblemDetail toProblemDetail(ErrorCode errorCode, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(errorCode.getHttpStatus());
        problemDetail.setTitle(errorCode.getTitle());
        problemDetail.setDetail(detail);
        problemDetail.setProperty("code", errorCode.name());
        problemDetail.setProperty("timestamp", LocalDateTime.now());
        return problemDetail;
    }
}
