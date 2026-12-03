package com.newtenco.blog.user;

import com.newtenco.blog.core.util.JwtUtil;
import com.newtenco.blog.core.util.Resp;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class UserController {

    private final UserService userService;

    @PostMapping("/join")
    public ResponseEntity<Resp<UserResponse.JoinDTO>> join(@Valid @RequestBody UserRequest.JoinDTO reqDTO) {
        return Resp.ok(userService.회원가입(reqDTO));
    }

    @PostMapping("/login")
    public ResponseEntity<Resp<UserResponse.UserDTO>> login(@Valid @RequestBody UserRequest.LoginDTO reqDTO) {
        UserResponse.LoginDTO loginDTO = userService.로그인(reqDTO);
        HttpHeaders headers = new HttpHeaders();
        headers.set(JwtUtil.HEADER, loginDTO.accessToken());
        return Resp.ok(loginDTO.user(), headers);
    }

    @GetMapping("/check-username")
    public ResponseEntity<Resp<UserResponse.AvailableDTO>> checkUsername(@RequestParam("username") String username) {
        return Resp.ok(userService.유저네임중복체크(username));
    }
}