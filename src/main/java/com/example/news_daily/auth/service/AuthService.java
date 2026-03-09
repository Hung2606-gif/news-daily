package com.example.news_daily.auth.service;

import com.example.news_daily.auth.dto.AuthResponse;
import com.example.news_daily.auth.dto.ForgotPasswordRequest;
import com.example.news_daily.auth.dto.LoginRequest;
import com.example.news_daily.auth.dto.MessageResponse;
import com.example.news_daily.auth.dto.ResetPasswordRequest;
import com.example.news_daily.auth.dto.RegisterRequest;
import com.example.news_daily.auth.dto.VerifyResetCodeRequest;
import com.example.news_daily.auth.dto.VerifyResetCodeResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
    MessageResponse sendForgotPasswordCode(ForgotPasswordRequest request);
    VerifyResetCodeResponse verifyForgotPasswordCode(VerifyResetCodeRequest request);
    MessageResponse resetPassword(ResetPasswordRequest request);

}

