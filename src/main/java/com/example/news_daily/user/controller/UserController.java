package com.example.news_daily.user.controller;

import com.example.news_daily.user.dto.UserResponse;
import com.example.news_daily.user.dto.UpdateProfileRequest;
import com.example.news_daily.user.dto.UpdateProfileResponse;
import com.example.news_daily.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getMyInfo() {
        return userService.getMyInfo();
    }

    @PatchMapping("/me")
    public UpdateProfileResponse updateMyInfo(@Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateMyInfo(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }
}

