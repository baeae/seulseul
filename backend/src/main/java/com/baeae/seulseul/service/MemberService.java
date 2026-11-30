package com.baeae.seulseul.service;

import com.baeae.seulseul.dto.LoginRequest;
import com.baeae.seulseul.dto.LoginResponse;
import com.baeae.seulseul.dto.MemberResponse;
import com.baeae.seulseul.dto.SignupRequest;
import com.baeae.seulseul.entity.Category;
import com.baeae.seulseul.entity.Member;
import com.baeae.seulseul.exception.BasicException;
import com.baeae.seulseul.exception.ErrorCode;
import com.baeae.seulseul.jwt.JWTUtil;
import com.baeae.seulseul.repository.CategoryRepository;
import com.baeae.seulseul.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {
    private static final List<String> DEFAULT_CATEGORIES = List.of("집안일", "차량", "업무", "경조사");

    private final MemberRepository memberRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTUtil jWTUtil;

    //회원가입
    @Transactional
    public MemberResponse signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) throw new BasicException(ErrorCode.DUPLICATE_EMAIL);

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        Member saved = memberRepository.save(new Member(request.getEmail(), encodedPassword, request.getNickname()));
        for (int i = 0; i < DEFAULT_CATEGORIES.size(); i++) {
            categoryRepository.save(Category.builder()
                    .member(saved)
                    .name(DEFAULT_CATEGORIES.get(i))
                    .sortOrder(i)
                    .build());
        }

        return MemberResponse.from(saved);
    }

    //로그인
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Member member =memberRepository.findByEmail(request.getEmail())
                .orElseThrow(()-> new BasicException(ErrorCode.LOGIN_FAILED));

        if(!passwordEncoder.matches(request.getPassword(), member.getPassword())) throw new BasicException(ErrorCode.LOGIN_FAILED);

        String token = jWTUtil.createJwt(member.getId());

        return new LoginResponse(token);
    }

}
