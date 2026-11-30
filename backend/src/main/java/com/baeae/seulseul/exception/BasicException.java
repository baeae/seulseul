package com.baeae.seulseul.exception;

import lombok.Getter;

@Getter
public class BasicException extends RuntimeException implements ErrorCodeProvider {

    private final ErrorCode errorCode;

    public BasicException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
