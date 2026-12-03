package com.newtenco.blog.user;

public class UserResponse {

    public record JoinDTO(Integer id, String username, String email) {

        public JoinDTO(User user) {
            this(user.getId(), user.getUsername(), user.getEmail());
        }
    }

    // 로그인한 회원의 정보. 로그인 응답의 본문이 된다
    public record UserDTO(Integer id, String username, String email) {

        public UserDTO(User user) {
            this(user.getId(), user.getUsername(), user.getEmail());
        }
    }

    // 로그인 결과. Controller가 토큰은 응답 헤더로, 회원 정보는 본문으로 나눈다
    public record LoginDTO(String accessToken, UserDTO user) {
    }

    public record AvailableDTO(boolean available) {
    }
}