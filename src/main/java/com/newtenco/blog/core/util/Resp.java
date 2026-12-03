package com.newtenco.blog.core.util;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.util.List;

public record Resp<T>(Integer status, String msg, T body) {

    public static <B> ResponseEntity<Resp<B>> ok(B body) {
        return ResponseEntity.ok(new Resp<>(200, "성공", body));
    }

    // 응답 헤더를 함께 보내는 성공 응답
    public static <B> ResponseEntity<Resp<B>> ok(B body, HttpHeaders headers) {
        return ResponseEntity.ok().headers(headers).body(new Resp<>(200, "성공", body));
    }

    // 실패 응답(입력값 오류 목록이 없을 때). 빈 목록을 채워 아래 fail()에 넘긴다
    public static ResponseEntity<Resp<ErrorBody>> fail(ErrorCode errorCode) {
        return fail(errorCode, List.of());
    }

    // 실패 응답. 응답에 들어갈 값을 모두 ErrorCode 상수 하나에서 꺼낸다
    public static ResponseEntity<Resp<ErrorBody>> fail(ErrorCode errorCode, List<FieldErrorDTO> errors) {
        // body.code에는 상수 이름(예: "BOARD_NOT_FOUND")을 넣는다
        ErrorBody body = new ErrorBody(errorCode.name(), errors);
        // 상태 줄의 코드(예: 404)를 정하고, 본문에 status 숫자·msg·body를 담는다
        return ResponseEntity.status(errorCode.getStatus())
                .body(new Resp<>(errorCode.getStatus().value(), errorCode.getMessage(), body));
    }

    // 실패할 때 body의 모양: {"code": "...", "errors": [...]}
    public record ErrorBody(String code, List<FieldErrorDTO> errors) {
    }

    // errors 목록의 원소 하나: 틀린 필드 이름과 그 이유
    public record FieldErrorDTO(String field, String message) {
    }
}