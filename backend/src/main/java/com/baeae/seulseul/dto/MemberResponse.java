package com.baeae.seulseul.dto;

import com.baeae.seulseul.entity.Member;
import lombok.Getter;

import java.time.LocalDateTime;

// 회원 응답 (비밀번호는 절대 넣지 않음)
@Getter
public class MemberResponse {

    private final Long id;
    private final String email;
    private final String nickname;
    private final LocalDateTime createdAt;

    private MemberResponse(Member member) {
        this.id = member.getId();
        this.email = member.getEmail();
        this.nickname = member.getNickname();
        this.createdAt = member.getCreatedAt();
    }

    // Member 엔티티 → 응답 DTO 변환
    public static MemberResponse from(Member member) {
        return new MemberResponse(member);
    }

}
