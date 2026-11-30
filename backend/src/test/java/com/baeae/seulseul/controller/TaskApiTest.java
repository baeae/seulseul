package com.baeae.seulseul.controller;

import com.baeae.seulseul.entity.Member;
import com.baeae.seulseul.entity.Task;
import com.baeae.seulseul.jwt.JWTUtil;
import com.baeae.seulseul.repository.MemberRepository;
import com.baeae.seulseul.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    TaskRepository taskRepository;

    @Autowired
    JWTUtil jwtUtil;

    private String tokenA;
    private String tokenB;
    private Long taskIdOfA;

    @BeforeEach
    void setUp() {
        Member a = memberRepository.save(new Member("a@test.com", "pw", "회원A"));
        Member b = memberRepository.save(new Member("b@test.com", "pw", "회원B"));
        tokenA = jwtUtil.createJwt(a.getId());
        tokenB = jwtUtil.createJwt(b.getId());
        taskIdOfA = taskRepository.save(
                Task.createOnce(a, null, "A의 할 일", null, LocalDate.of(2099, 12, 31))).getId();
    }

    @Test
    @DisplayName("토큰 없이 홈 → 401")
    void noTokenIs401() throws Exception {
        mockMvc.perform(get("/api/tasks/home"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("토큰 넣고 홈 → 200")
    void withTokenIs200() throws Exception {
        mockMvc.perform(get("/api/tasks/home")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relaxed[0].title").value("A의 할 일"));
    }

    @Test
    @DisplayName("남의 할 일 조회 → 403")
    void otherMembersTaskIs403() throws Exception {
        mockMvc.perform(get("/api/tasks/" + taskIdOfA)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_TASK_OWNER"));
    }

    @Test
    @DisplayName("반복하는 일인데 주기 없음 → 400")
    void repeatWithoutIntervalIs400() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"REPEAT\",\"title\":\"청소\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INTERVAL_REQUIRED"));
    }

    @Test
    @DisplayName("할 일 11개 → 2페이지에 1개")
    void searchPaging() throws Exception {
        Member a = memberRepository.findById(jwtUtil.getMemberId(tokenA)).orElseThrow();
        for (int i = 1; i <= 10; i++) {
            taskRepository.save(Task.createOnce(a, null, "할 일" + i, null, LocalDate.of(2099, 12, 31)));
        }

        mockMvc.perform(get("/api/tasks")
                        .param("page", "1")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(11))
                .andExpect(jsonPath("$.page.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    @DisplayName("제목 키워드와 종류로 검색")
    void searchByKeywordAndType() throws Exception {
        Member a = memberRepository.findById(jwtUtil.getMemberId(tokenA)).orElseThrow();
        taskRepository.save(Task.createRepeat(a, null, "화장실 청소", null, 7, null));
        taskRepository.save(Task.createRepeat(a, null, "분리수거", null, 3, null));

        mockMvc.perform(get("/api/tasks")
                        .param("keyword", "청소")
                        .param("type", "REPEAT")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("화장실 청소"));
    }

    @Test
    @DisplayName("완료 목록에는 완료한 할 일만")
    void completedList() throws Exception {
        mockMvc.perform(post("/api/tasks/" + taskIdOfA + "/completion")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/tasks/completed")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("A의 할 일"));
    }

}
