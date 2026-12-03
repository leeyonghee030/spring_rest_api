package com.newtenco.blog.core.handler;

import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.core.util.Resp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ApiException: 우리 코드가 직접 던진 예외(예: 없는 글 → BOARD_NOT_FOUND)
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> exApi(ApiException e) {
        return Resp.fail(e.getErrorCode());
    }

    // MethodArgumentNotValidException: @Valid 검증 실패(예: 유저네임이 비어 있음)
    // 틀린 칸마다 field와 message를 하나씩 담는다
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> exValidation(MethodArgumentNotValidException e) {
        List<Resp.FieldErrorDTO> errors = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> new Resp.FieldErrorDTO(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return Resp.fail(ErrorCode.INVALID_INPUT, errors);
    }

    // MethodArgumentTypeMismatchException: 주소 값의 타입이 틀림(예: /api/boards/abc의 abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> exTypeMismatch(MethodArgumentTypeMismatchException e) {
        return Resp.fail(ErrorCode.INVALID_INPUT);
    }

    // HttpMessageNotReadableException: 요청 본문을 JSON으로 읽지 못함(문법이 깨진 JSON, 본문 없음 등)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> exNotReadable(HttpMessageNotReadableException e) {
        return Resp.fail(ErrorCode.INVALID_INPUT);
    }

    // Exception: 위에서 잡지 못한 나머지 예외가 모두 여기로 온다
    // Spring이 던진 예외도 우리가 정한 {status, msg, body} 모양으로 바꿔서 내려준다
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> exUnknown(Exception e) {
        // ① ErrorResponse: Spring 예외에 붙은 표시(인터페이스). 응답할 상태 코드와 헤더를 알고 있다
        //    (예: 없는 주소 404, 지원하지 않는 메서드 405, JSON이 아닌 본문 415)
        if (e instanceof ErrorResponse er) {
            // ② Spring이 정한 상태 코드에 맞는 우리 ErrorCode를 고른다
            ErrorCode errorCode = toErrorCode(er.getStatusCode());
            if (errorCode != null) {
                // ③ 본문은 우리 Resp 모양, 헤더는 Spring 예외의 것(405의 Allow 등)으로 응답한다
                ResponseEntity<Resp<Resp.ErrorBody>> response = Resp.fail(errorCode);
                return new ResponseEntity<>(response.getBody(), er.getHeaders(), response.getStatusCode());
            }
        }
        // ④ 여기까지 왔다면 예상하지 못한 오류(주로 우리 코드의 버그). 로그를 남기고 500으로 응답한다
        log.error("예상하지 못한 오류", e);
        return Resp.fail(ErrorCode.INTERNAL_ERROR);
    }

    // Spring이 정해 둔 상태 코드에 맞는 ErrorCode. 아직 코드를 정하지 않은 상태면 null
    private ErrorCode toErrorCode(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> ErrorCode.INVALID_INPUT;
            case 404 -> ErrorCode.API_NOT_FOUND;
            case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
            case 415 -> ErrorCode.MEDIA_TYPE_NOT_SUPPORTED;
            default -> null;
        };
    }
}