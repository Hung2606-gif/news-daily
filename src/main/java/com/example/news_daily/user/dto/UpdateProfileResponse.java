package com.example.news_daily.user.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateProfileResponse {

    private UserResponse user;
    private String accessToken;
}

