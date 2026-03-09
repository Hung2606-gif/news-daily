package com.example.news_daily.user.service;

import com.example.news_daily.user.dto.UserResponse;
import com.example.news_daily.user.dto.UpdateProfileRequest;
import com.example.news_daily.user.dto.UpdateProfileResponse;

import java.util.List;

public interface UserService {

    UserResponse getMyInfo();

    UpdateProfileResponse updateMyInfo(UpdateProfileRequest request);

    List<UserResponse> getAllUsers();
}

