package com.example.news_daily.auth.controller;

import com.example.news_daily.auth.dto.AuthResponse;
import com.example.news_daily.auth.dto.ForgotPasswordRequest;
import com.example.news_daily.auth.dto.LoginRequest;
import com.example.news_daily.auth.dto.MessageResponse;
import com.example.news_daily.auth.dto.ResetPasswordRequest;
import com.example.news_daily.auth.dto.RegisterRequest;
import com.example.news_daily.auth.dto.VerifyResetCodeRequest;
import com.example.news_daily.auth.dto.VerifyResetCodeResponse;
import com.example.news_daily.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/forgot-password/request-code")
    public ResponseEntity<MessageResponse> requestForgotPasswordCode(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        return ResponseEntity.ok(authService.sendForgotPasswordCode(request));
    }

    @PostMapping("/forgot-password/verify-code")
    public ResponseEntity<VerifyResetCodeResponse> verifyForgotPasswordCode(
            @Valid @RequestBody VerifyResetCodeRequest request
    ) {
        return ResponseEntity.ok(authService.verifyForgotPasswordCode(request));
    }

    @PostMapping("/forgot-password/reset")
    public ResponseEntity<MessageResponse> resetForgotPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        return ResponseEntity.ok(authService.resetPassword(request));
    }

}

