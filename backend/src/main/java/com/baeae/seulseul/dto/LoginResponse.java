package com.baeae.seulseul.dto;

import lombok.Getter;

// 로그인 응답: 발급한 JWT
@Getter
public class LoginResponse {

    private final String token;

    public LoginResponse(String token) {
        this.token = token;
    }

}
