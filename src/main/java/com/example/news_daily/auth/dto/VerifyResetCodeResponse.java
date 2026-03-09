package com.example.news_daily.auth.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class VerifyResetCodeResponse {
    String message;
    String resetToken;
}

