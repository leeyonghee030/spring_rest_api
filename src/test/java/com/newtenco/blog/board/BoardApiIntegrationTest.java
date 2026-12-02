package com.newtenco.blog.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest        // 테스트 전에 서버를 띄울 때처럼 스프링 컨테이너를 만든다
@AutoConfigureMockMvc  // 가짜 요청을 보내는 MockMvc를 빈으로 만든다
class BoardApiIntegrationTest {

    @Autowired  // 컨테이너가 만든 MockMvc 빈을 받는다
    private MockMvc mockMvc;

    @Test  // 테스트 하나. JUnit이 이 메서드를 찾아 실행한다
    @DisplayName("글 목록 0번 쪽은 최신 글 3개와 쪽 정보를 돌려준다")
    void list_firstPage() throws Exception {
        mockMvc.perform(get("/api/boards"))                    // GET /api/boards 요청을 보낸다
                .andExpect(status().isOk())                    // 응답 상태 코드가 200인지
                .andExpect(jsonPath("$.status").value(200))    // JSON의 status 값이 200인지
                .andExpect(jsonPath("$.msg").value("성공"))
                .andExpect(jsonPath("$.body.boards.length()").value(3)) // boards 배열에 글이 3개인지
                .andExpect(jsonPath("$.body.boards[0].id").value(5))   // 첫 번째 글 id가 5인지(최신 글 먼저)
                .andExpect(jsonPath("$.body.boards[1].id").value(4))
                .andExpect(jsonPath("$.body.boards[2].id").value(3))
                .andExpect(jsonPath("$.body.number").value(0))
                .andExpect(jsonPath("$.body.totalPage").value(2))
                .andExpect(jsonPath("$.body.isFirst").value(true))
                .andExpect(jsonPath("$.body.isLast").value(false));
    }
}