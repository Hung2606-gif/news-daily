package com.example.news_daily.user.dto;

import com.example.news_daily.user.entity.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private Long id;
    private String email;
    private String fullName;
    private Role role;
}

