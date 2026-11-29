package com.baeae.seulseul.exception;

import lombok.Getter;

@Getter
public class BasicException extends RuntimeException implements ErrorCodeProvider {

    private final ErrorCode errorCode;

    public BasicException(ErrorCode errorCode) {
        super(errorCode.getMessage()); // 로그에 메시지가 보이도록 부모에도 전달
        this.errorCode = errorCode;
    }
}
