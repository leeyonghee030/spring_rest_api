package com.newtenco.blog.core.handler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorResponseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("없는 주소는 404 API_NOT_FOUND이다")
    void apiNotFound() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.msg").value("요청한 주소를 찾을 수 없습니다"))
                .andExpect(jsonPath("$.body.code").value("API_NOT_FOUND"))
                .andExpect(jsonPath("$.body.errors").isEmpty());
    }

    @Test
    @DisplayName("지원하지 않는 메서드는 405 METHOD_NOT_ALLOWED이고 Allow 헤더가 붙는다")
    void methodNotAllowed() throws Exception {
        mockMvc.perform(put("/api/boards"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "GET"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.msg").value("지원하지 않는 요청 방식입니다"))
                .andExpect(jsonPath("$.body.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    @DisplayName("JSON이 아닌 본문은 415 MEDIA_TYPE_NOT_SUPPORTED이다")
    void mediaTypeNotSupported() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("love"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.body.code").value("MEDIA_TYPE_NOT_SUPPORTED"));
    }

    @Test
    @DisplayName("문법이 깨진 JSON 본문은 400 INVALID_INPUT이다")
    void brokenJson() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"love\","))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"));
    }
}