package com.example.news_daily.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @Size(max = 120, message = "Full name must be <= 120 characters")
    private String fullName;

    @Pattern(
            regexp = "^$|^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$",
            message = "Invalid email format"
    )
    private String email;

    @Pattern(
            regexp = "^$|.{8,72}$",
            message = "New password must be between 8 and 72 characters"
    )
    private String newPassword;
}

