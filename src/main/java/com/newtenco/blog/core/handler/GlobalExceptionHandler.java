package com.newtenco.blog.core.handler;

import com.newtenco.blog.core.util.ErrorCode;
import com.newtenco.blog.core.util.Resp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> exApi(ApiException e) {
        return Resp.fail(e.getErrorCode());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> exTypeMismatch(MethodArgumentTypeMismatchException e) {
        return Resp.fail(ErrorCode.INVALID_INPUT);
    }

    // 요청 본문을 JSON으로 읽지 못했다(문법이 깨진 JSON, 본문 없음 등)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> exNotReadable(HttpMessageNotReadableException e) {
        return Resp.fail(ErrorCode.INVALID_INPUT);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Resp<Resp.ErrorBody>> exUnknown(Exception e) {
        if (e instanceof ErrorResponse er) {
            ErrorCode errorCode = toErrorCode(er.getStatusCode());
            if (errorCode != null) {
                ResponseEntity<Resp<Resp.ErrorBody>> response = Resp.fail(errorCode);
                return new ResponseEntity<>(response.getBody(), er.getHeaders(), response.getStatusCode());
            }
        }
        log.error("예상하지 못한 오류", e);
        return Resp.fail(ErrorCode.INTERNAL_ERROR);
    }

    // Spring이 정해 둔 상태 코드에 맞는 ErrorCode. 아직 코드를 정하지 않은 상태면 null
    private ErrorCode toErrorCode(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> ErrorCode.API_NOT_FOUND;
            case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
            case 415 -> ErrorCode.MEDIA_TYPE_NOT_SUPPORTED;
            default -> null;
        };
    }
}