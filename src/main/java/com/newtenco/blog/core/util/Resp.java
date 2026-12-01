package com.newtenco.blog.core.util;

import org.springframework.http.ResponseEntity;

import java.util.List;

public record Resp<T>(Integer status, String msg, T body) {

   public  static <B> ResponseEntity<Resp<B>> ok(B body){
       return ResponseEntity.ok(new Resp<>(200, "성공", body));
   }

    public record FieldErrorDto(String field, String message) {
    }

    public record ErrorBody(String code, List<FieldErrorDto> errors) {
    }



    public static ResponseEntity<Resp<ErrorBody>> fail(ErrorCode errorCode){
        return fail(errorCode, List.of());
    }



   public static ResponseEntity<Resp<ErrorBody>> fail(ErrorCode errorCode, List<FieldErrorDto> errors) {
       ErrorBody body = new ErrorBody(errorCode.name(), errors);
       return ResponseEntity.status(errorCode.getStatus())
               .body(new Resp<>(errorCode.getStatus().value(), errorCode.getMessage(), body));
   }



}