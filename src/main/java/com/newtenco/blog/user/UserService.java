package com.newtenco.blog.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse.JoinDTO 회원가입(UserRequest.JoinDTO reqDTO) {
        String encPassword = passwordEncoder.encode(reqDTO.password());
        User user = userRepository.save(reqDTO.toEntity(encPassword));
        return new UserResponse.JoinDTO(user);
    }
}