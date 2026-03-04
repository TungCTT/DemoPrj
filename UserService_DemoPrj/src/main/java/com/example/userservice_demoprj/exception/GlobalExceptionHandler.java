package com.example.userservice_demoprj.exception;

import com.example.userservice_demoprj.dto.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntimeException(RuntimeException ex) {
        String message = ex.getMessage();
        int code;
        HttpStatus status;

        if (message != null && (message.contains("Invalid username") || message.contains("Invalid password"))) {
            code = 401;
            status = HttpStatus.UNAUTHORIZED;
        } else if (message != null && message.contains("already exists")) {
            code = 409;
            status = HttpStatus.CONFLICT;
        } else if (message != null && message.contains("not found")) {
            code = 404;
            status = HttpStatus.NOT_FOUND;
        } else {
            code = 500;
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return ResponseEntity.status(status)
                .body(ApiResponse.<Void>builder()
                        .code(code)
                        .message(message)
                        .build());
    }
}

