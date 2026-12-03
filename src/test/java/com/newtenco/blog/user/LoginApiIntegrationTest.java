package com.newtenco.blog.user;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.newtenco.blog.core.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoginApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("로그인에 성공하면 토큰은 Authorization 헤더로, 회원 정보는 본문으로 온다")
    void login() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ssar","password":"1234"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(JwtUtil.HEADER, startsWith(JwtUtil.TOKEN_PREFIX)))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.body.id").value(1))
                .andExpect(jsonPath("$.body.username").value("ssar"))
                .andExpect(jsonPath("$.body.email").value("ssar@metacoding.com"))
                .andExpect(jsonPath("$.body.password").doesNotExist());
    }

    @Test
    @DisplayName("토큰에는 회원 번호와 유저네임이 들어 있고 30분 뒤에 만료된다")
    void login_tokenClaims() throws Exception {
        String header = mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ssar","password":"1234"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeader(JwtUtil.HEADER);

        DecodedJWT jwt = JWT.decode(header.substring(JwtUtil.TOKEN_PREFIX.length()));
        assertThat(jwt.getAlgorithm()).isEqualTo("HS512");
        assertThat(jwt.getSubject()).isEqualTo("ssar");
        assertThat(jwt.getClaim("id").asInt()).isEqualTo(1);
        assertThat(jwt.getClaim("username").asString()).isEqualTo("ssar");
        assertThat(jwt.getClaim("password").isMissing()).isTrue();
        assertThat(Duration.between(jwt.getIssuedAtAsInstant(), jwt.getExpiresAtAsInstant()))
                .isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    @DisplayName("비밀번호가 틀리면 401 LOGIN_FAILED이고 토큰을 주지 않는다")
    void login_wrongPassword() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ssar","password":"5678"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist(JwtUtil.HEADER))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.msg").value("유저네임 또는 비밀번호가 일치하지 않습니다"))
                .andExpect(jsonPath("$.body.code").value("LOGIN_FAILED"));
    }

    @Test
    @DisplayName("없는 유저네임도 비밀번호가 틀렸을 때와 같은 401 LOGIN_FAILED이다")
    void login_unknownUsername() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"nobody","password":"1234"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.msg").value("유저네임 또는 비밀번호가 일치하지 않습니다"))
                .andExpect(jsonPath("$.body.code").value("LOGIN_FAILED"));
    }

    @Test
    @DisplayName("빈 비밀번호는 로그인을 시도하지 않고 400 INVALID_INPUT이다")
    void login_blankPassword() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ssar","password":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.body.errors[0].field").value("password"))
                .andExpect(jsonPath("$.body.errors[0].message").value("비밀번호를 입력해주세요"));
    }
}