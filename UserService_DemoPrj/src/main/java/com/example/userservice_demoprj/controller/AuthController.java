package com.example.userservice_demoprj.controller;

import com.example.userservice_demoprj.dto.request.LoginRequest;
import com.example.userservice_demoprj.dto.request.RegisterRequest;
import com.example.userservice_demoprj.dto.response.ApiResponse;
import com.example.userservice_demoprj.dto.response.AuthResponse;
import com.example.userservice_demoprj.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }
}
