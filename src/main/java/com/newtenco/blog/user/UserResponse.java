package com.newtenco.blog.user;

public class UserResponse {

    public record JoinDTO(Integer id, String username, String email) {

        public JoinDTO(User user) {
            this(user.getId(), user.getUsername(), user.getEmail());
        }
    }
}