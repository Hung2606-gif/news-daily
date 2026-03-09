package com.example.news_daily.config;

import com.example.news_daily.user.entity.Role;
import com.example.news_daily.user.entity.User;
import com.example.news_daily.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("dev")
@ConditionalOnProperty(prefix = "app.seed.default-admin", name = "enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.default-admin.email:}")
    private String adminEmail;

    @Value("${app.seed.default-admin.password:}")
    private String adminRawPassword;

    @Value("${app.seed.default-admin.full-name:System Admin}")
    private String adminFullName;

    @Override
    public void run(String... args) {
        if (!StringUtils.hasText(adminEmail) || !StringUtils.hasText(adminRawPassword)) {
            log.warn("Skip default admin seeding because email/password is missing.");
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            return;
        }

        User admin = User.builder()
                .email(normalizedEmail)
                .fullName(StringUtils.hasText(adminFullName) ? adminFullName.trim() : "System Admin")
                .password(passwordEncoder.encode(adminRawPassword))
                .role(Role.ADMIN)
                .build();

        userRepository.save(admin);
        log.info("Seeded default admin account for dev profile: {}", normalizedEmail);
    }
}

