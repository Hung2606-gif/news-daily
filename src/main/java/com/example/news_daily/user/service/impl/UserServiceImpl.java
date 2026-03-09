package com.example.news_daily.user.service.impl;

import com.example.news_daily.common.security.jwt.JwtTokenProvider;
import com.example.news_daily.user.dto.UserResponse;
import com.example.news_daily.user.dto.UpdateProfileRequest;
import com.example.news_daily.user.dto.UpdateProfileResponse;
import com.example.news_daily.user.entity.User;
import com.example.news_daily.user.repository.UserRepository;
import com.example.news_daily.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public UserResponse getMyInfo() {
        User user = getCurrentUser();

        return mapToResponse(user);
    }

    @Override
    public UpdateProfileResponse updateMyInfo(UpdateProfileRequest request) {
        User user = getCurrentUser();

        if (request.getCurrentPassword() == null || request.getCurrentPassword().isBlank()) {
            throw new RuntimeException("Current password is required");
        }

        if (user.getPassword() == null || !passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        String nextEmail = user.getEmail();

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String normalizedEmail = request.getEmail().trim().toLowerCase();
            if (!normalizedEmail.equalsIgnoreCase(user.getEmail())
                    && userRepository.findByEmail(normalizedEmail).isPresent()) {
                throw new RuntimeException("Email already exists");
            }
            user.setEmail(normalizedEmail);
            nextEmail = normalizedEmail;
        }

        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        User savedUser = userRepository.save(user);
        String token = jwtTokenProvider.generateToken(nextEmail, "ROLE_" + savedUser.getRole().name());

        return UpdateProfileResponse.builder()
                .user(mapToResponse(savedUser))
                .accessToken(token)
                .build();
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

