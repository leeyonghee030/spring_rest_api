package com.newtenco.blog.core.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("로그인 화면은 없다. /login은 POST만 받으므로 GET은 405 METHOD_NOT_ALLOWED이다")
    void noLoginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "POST"))
                .andExpect(jsonPath("$.body.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    @DisplayName("API 응답은 다른 화면의 프레임에 들어갈 수 없다")
    void apiFrameOptionsDeny() throws Exception {
        mockMvc.perform(get("/api/boards"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "DENY"));
    }

    @Test
    @DisplayName("H2 콘솔 주소는 H2 콘솔 전용 체인이 맡아 같은 출처의 프레임을 허용한다")
    void h2ConsoleFrameOptionsSameOrigin() throws Exception {
        mockMvc.perform(get("/h2-console/"))
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"));
    }
}