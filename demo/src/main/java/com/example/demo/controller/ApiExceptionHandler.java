package com.example.demo.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// [7주차 연습문제 2] @RestController 들의 예외를 한 곳에서 JSON으로 처리 (try-catch 중복 제거)
@RestControllerAdvice(annotations = RestController.class) // 화면(@Controller)에는 적용하지 않는다
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class) // 중복 아이디, 허용되지 않는 권한, 없는 회원 등
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); // 400 + {"error": ...}
    }

    @ExceptionHandler(IllegalStateException.class) // [13주차] 단계1 : 정원마감·이미신청 -> 409 Conflict
    public ResponseEntity<Map<String, String>> conflict(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
    }
}