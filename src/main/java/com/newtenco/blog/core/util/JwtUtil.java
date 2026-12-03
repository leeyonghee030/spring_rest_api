package com.newtenco.blog.core.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.newtenco.blog.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class JwtUtil {

    // 토큰을 담는 헤더 이름과 토큰 앞에 붙이는 말. HTTP 규칙이라 실행 환경마다 바뀌지 않는다
    public static final String HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    private final Algorithm algorithm;
    private final Duration accessTokenExpiration;

    // 서명 키와 유효 시간은 설정 파일에서 받는다
    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.access-token-expiration}") Duration accessTokenExpiration) {
        this.algorithm = Algorithm.HMAC512(secret);
        this.accessTokenExpiration = accessTokenExpiration;
    }

    // 로그인한 회원의 액세스 토큰을 만든다. 페이로드는 누구나 읽을 수 있으므로 비밀번호·이메일은 넣지 않는다
    public String create(User user) {
        // 발급 시각과 만료 시각을 같은 시각에서 계산하려고 지금 시각을 한 번만 구한다
        Instant now = Instant.now();
        String jwt = JWT.create()
                // sub(토큰의 주인): 유저네임
                .withSubject(user.getUsername())
                // 직접 정한 클레임: 회원 번호와 유저네임
                .withClaim("id", user.getId())
                .withClaim("username", user.getUsername())
                // iat(발급 시각)
                .withIssuedAt(now)
                // exp(만료 시각): 발급 시각에 설정의 유효 시간을 더한 값
                .withExpiresAt(now.plus(accessTokenExpiration))
                // 헤더와 페이로드를 인코딩하고 algorithm으로 서명을 붙여 토큰 문자열을 만든다
                .sign(algorithm);
        // 앞에 "Bearer "를 붙여 돌려준다. 클라이언트는 받은 값을 그대로 Authorization 헤더에 넣는다
        return TOKEN_PREFIX + jwt;
    }
}