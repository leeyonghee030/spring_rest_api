package com.newtenco.blog.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserApiIntegrationTest {

    private static final String JOIN_JSON = """
            {"username":"love","password":"1234","email":"love@metacoding.com"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    @DisplayName("회원가입은 새 회원의 id·username·email을 돌려주고 비밀번호는 돌려주지 않는다")
    void join() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JOIN_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.body.id").isNumber())
                .andExpect(jsonPath("$.body.username").value("love"))
                .andExpect(jsonPath("$.body.email").value("love@metacoding.com"))
                .andExpect(jsonPath("$.body.password").doesNotExist());
    }

    @Test
    @Transactional
    @DisplayName("회원가입한 비밀번호는 BCrypt 해시로 저장되고 원래 비밀번호와 맞는다")
    void join_passwordEncoded() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JOIN_JSON))
                .andExpect(status().isOk());

        User user = userRepository.findByUsername("love").orElseThrow();
        assertThat(user.getPassword()).startsWith("$2a$10$").hasSize(60);
        assertThat(passwordEncoder.matches("1234", user.getPassword())).isTrue();
    }

    @Test
    @DisplayName("규칙에 어긋난 칸이 여럿이면 400 INVALID_INPUT과 함께 틀린 칸을 모두 돌려준다")
    void join_invalidFields() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ab","password":"1","email":"abc"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.body.errors", hasSize(3)))
                .andExpect(jsonPath("$.body.errors[*].field",
                        containsInAnyOrder("username", "password", "email")));
    }

    @Test
    @DisplayName("이메일이 30자를 넘으면 데이터베이스에 닿기 전에 400으로 막는다")
    void join_emailTooLong() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"longmail","password":"1234","email":"longlonglonglong@metacoding.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.body.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.body.errors[0].field").value("email"))
                .andExpect(jsonPath("$.body.errors[0].message").value("이메일은 30자 이하여야 합니다"));
    }

    @Test
    @DisplayName("이미 있는 유저네임으로 가입하면 400 USERNAME_DUPLICATE이다")
    void join_duplicateUsername() throws Exception {
        mockMvc.perform(post("/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ssar","password":"1234","email":"ssar@metacoding.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.msg").value("이미 사용 중인 유저네임입니다"))
                .andExpect(jsonPath("$.body.code").value("USERNAME_DUPLICATE"));
    }

    @Test
    @DisplayName("이미 있는 유저네임은 사용할 수 없다고 알려 준다")
    void checkUsername_taken() throws Exception {
        mockMvc.perform(get("/check-username").param("username", "ssar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.available").value(false));
    }

    @Test
    @DisplayName("없는 유저네임은 사용할 수 있다고 알려 준다")
    void checkUsername_available() throws Exception {
        mockMvc.perform(get("/check-username").param("username", "hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.available").value(true));
    }
}