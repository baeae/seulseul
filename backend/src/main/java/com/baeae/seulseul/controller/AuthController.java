package com.baeae.seulseul.controller;

import com.baeae.seulseul.dto.LoginRequest;
import com.baeae.seulseul.dto.SignupRequest;
import com.baeae.seulseul.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "회원", description = "회원가입, 로그인 (토큰 없이 호출)")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final MemberService memberService;

    //회원가입
    @Operation(summary = "회원가입", description = "이메일 중복이면 409. 가입하면 기본 카테고리 4개(집안일, 차량, 업무, 경조사)가 생겨요")
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
        return new ResponseEntity<>(memberService.signup(request), HttpStatus.CREATED);
    }

    //로그인
    @Operation(summary = "로그인", description = "JWT 발급. 응답의 token을 오른쪽 위 Authorize에 넣으면 다른 API를 호출할 수 있어요")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return new ResponseEntity<>(memberService.login(request), HttpStatus.OK);
    }
}
