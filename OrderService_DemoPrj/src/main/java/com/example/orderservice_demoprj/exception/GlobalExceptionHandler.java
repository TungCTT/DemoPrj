package com.example.orderservice_demoprj.exception;

import com.example.orderservice_demoprj.dto.response.ApiResponse;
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

        if (message != null && message.contains("not found")) {
            code = 404;
            status = HttpStatus.NOT_FOUND;
        } else {
            code = 500;
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return ResponseEntity.status(status)
                .body(ApiResponse.error(code, message));
    }
}
