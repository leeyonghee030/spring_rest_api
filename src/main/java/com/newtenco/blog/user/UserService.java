package com.newtenco.blog.user;

import com.newtenco.blog.core.handler.ApiException;
import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.core.util.JwtUtil;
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
    private final JwtUtil jwtUtil;

    @Transactional
    public UserResponse.JoinDTO 회원가입(UserRequest.JoinDTO reqDTO) {
        if (userRepository.existsByUsername(reqDTO.username())) {
            throw new ApiException(ErrorCode.USERNAME_DUPLICATE);
        }
        String encPassword = passwordEncoder.encode(reqDTO.password());
        User user = userRepository.save(reqDTO.toEntity(encPassword));
        return new UserResponse.JoinDTO(user);
    }

    public UserResponse.LoginDTO 로그인(UserRequest.LoginDTO reqDTO) {
        User user = userRepository.findByUsername(reqDTO.username())
                .orElseThrow(() -> new ApiException(ErrorCode.LOGIN_FAILED));
        // matches(받은 비밀번호, 저장된 해시): 해시 안의 솔트로 받은 비밀번호를 다시 해시해 비교한다
        if (!passwordEncoder.matches(reqDTO.password(), user.getPassword())) {
            throw new ApiException(ErrorCode.LOGIN_FAILED);
        }
        String accessToken = jwtUtil.create(user);
        return new UserResponse.LoginDTO(accessToken, new UserResponse.UserDTO(user));
    }

    public UserResponse.AvailableDTO 유저네임중복체크(String username) {
        boolean available = !userRepository.existsByUsername(username);
        return new UserResponse.AvailableDTO(available);
    }
}