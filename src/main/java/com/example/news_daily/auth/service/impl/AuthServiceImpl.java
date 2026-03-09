package com.example.news_daily.auth.service.impl;

import com.example.news_daily.auth.dto.AuthResponse;
import com.example.news_daily.auth.dto.ForgotPasswordRequest;
import com.example.news_daily.auth.dto.LoginRequest;
import com.example.news_daily.auth.dto.MessageResponse;
import com.example.news_daily.auth.dto.RegisterRequest;
import com.example.news_daily.auth.dto.ResetPasswordRequest;
import com.example.news_daily.auth.dto.VerifyResetCodeRequest;
import com.example.news_daily.auth.dto.VerifyResetCodeResponse;
import com.example.news_daily.auth.service.AuthService;
import com.example.news_daily.common.exception.EmailDeliveryException;
import com.example.news_daily.common.security.jwt.JwtTokenProvider;
import com.example.news_daily.user.entity.Role;
import com.example.news_daily.user.entity.User;
import com.example.news_daily.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    private final ConcurrentHashMap<String, PasswordResetSession> passwordResetSessions = new ConcurrentHashMap<>();

    @Value("${app.auth.password-reset.code-expiration-minutes:10}")
    private long codeExpirationMinutes;

    @Value("${app.auth.password-reset.token-expiration-minutes:15}")
    private long tokenExpirationMinutes;

    @Value("${app.auth.password-reset.max-code-attempts:5}")
    private int maxCodeAttempts;

    @Value("${app.auth.password-reset.resend-cooldown-seconds:60}")
    private long resendCooldownSeconds;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.auth.password-reset.mail-subject:[News Daily] Verification code}")
    private String resetMailSubject;

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_USER");

        String token = jwtTokenProvider.generateToken(authentication.getName(), role);
        return AuthResponse.builder()
                .accessToken(token)
                .build();
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(Role.USER)
                .build();
        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getEmail(), "ROLE_" + user.getRole().name());
        return AuthResponse.builder()
                .accessToken(token)
                .build();
    }

    @Override
    public MessageResponse sendForgotPasswordCode(ForgotPasswordRequest request) {
        cleanupExpiredSessions();

        String normalizedEmail = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new RuntimeException("Email does not exist"));

        long now = Instant.now().toEpochMilli();
        PasswordResetSession existingSession = passwordResetSessions.get(normalizedEmail);
        if (existingSession != null && existingSession.nextResendAllowedAt() > now) {
            long waitSeconds = Math.max(1, (existingSession.nextResendAllowedAt() - now + 999) / 1000);
            throw new RuntimeException("Please wait " + waitSeconds + " second(s) before requesting a new code");
        }

        String verificationCode = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
        long codeExpiresAt = now + codeExpirationMinutes * 60_000;

        passwordResetSessions.remove(normalizedEmail);
        sendResetCodeEmail(user.getEmail(), user.getFullName(), verificationCode);

        String encodedCode = passwordEncoder.encode(verificationCode);
        long nextResendAllowedAt = now + resendCooldownSeconds * 1000;
        passwordResetSessions.put(normalizedEmail, new PasswordResetSession(
                encodedCode,
                codeExpiresAt,
                null,
                0,
                0,
                nextResendAllowedAt
        ));

        return MessageResponse.builder()
                .message("Verification code sent to your email.")
                .build();
    }

    @Override
    public VerifyResetCodeResponse verifyForgotPasswordCode(VerifyResetCodeRequest request) {
        cleanupExpiredSessions();

        String normalizedEmail = normalizeEmail(request.getEmail());
        PasswordResetSession session = passwordResetSessions.get(normalizedEmail);
        if (session == null || session.codeHash() == null) {
            throw new RuntimeException("Verification code is missing or expired");
        }

        if (Instant.now().toEpochMilli() > session.codeExpiresAt()) {
            passwordResetSessions.remove(normalizedEmail);
            throw new RuntimeException("Verification code has expired");
        }

        if (session.failedCodeAttempts() >= maxCodeAttempts) {
            passwordResetSessions.remove(normalizedEmail);
            throw new RuntimeException("Too many failed verification attempts. Please request a new code");
        }

        String submittedCode = request.getCode() == null ? "" : request.getCode().trim();
        if (!passwordEncoder.matches(submittedCode, session.codeHash())) {
            int nextFailedAttempts = session.failedCodeAttempts() + 1;
            if (nextFailedAttempts >= maxCodeAttempts) {
                passwordResetSessions.remove(normalizedEmail);
                throw new RuntimeException("Too many failed verification attempts. Please request a new code");
            }

            passwordResetSessions.put(normalizedEmail, new PasswordResetSession(
                    session.codeHash(),
                    session.codeExpiresAt(),
                    null,
                    0,
                    nextFailedAttempts,
                    session.nextResendAllowedAt()
            ));
            throw new RuntimeException("Invalid verification code");
        }

        String resetToken = UUID.randomUUID().toString();
        long tokenExpiresAt = Instant.now().toEpochMilli() + tokenExpirationMinutes * 60_000;
        passwordResetSessions.put(normalizedEmail, new PasswordResetSession(
                null,
                0,
                resetToken,
                tokenExpiresAt,
                0,
                0
        ));

        return VerifyResetCodeResponse.builder()
                .message("Code verified successfully.")
                .resetToken(resetToken)
                .build();
    }

    @Override
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        cleanupExpiredSessions();

        String normalizedEmail = normalizeEmail(request.getEmail());
        PasswordResetSession session = passwordResetSessions.get(normalizedEmail);
        if (session == null || session.resetToken() == null) {
            throw new RuntimeException("Reset session is missing or expired");
        }

        if (Instant.now().toEpochMilli() > session.tokenExpiresAt()) {
            passwordResetSessions.remove(normalizedEmail);
            throw new RuntimeException("Reset session has expired");
        }

        String submittedToken = request.getVerificationToken() == null ? "" : request.getVerificationToken().trim();
        if (!session.resetToken().equals(submittedToken)) {
            throw new RuntimeException("Invalid reset token");
        }

        String newPassword = request.getNewPassword() == null ? "" : request.getNewPassword();
        String confirmPassword = request.getConfirmPassword() == null ? "" : request.getConfirmPassword();
        if (!newPassword.equals(confirmPassword)) {
            throw new RuntimeException("Confirm password does not match");
        }
        if (newPassword.length() < 8) {
            throw new RuntimeException("Password must be at least 8 characters");
        }

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new RuntimeException("Email does not exist"));
        if (user.getPassword() != null && !user.getPassword().isBlank()
                && passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new RuntimeException("New password must be different from current password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        passwordResetSessions.remove(normalizedEmail);

        return MessageResponse.builder()
                .message("Password reset successful.")
                .build();
    }

    private void sendResetCodeEmail(String toEmail, String fullName, String verificationCode) {
        if (fromEmail == null || fromEmail.isBlank() || mailPassword == null || mailPassword.isBlank()) {
            throw new EmailDeliveryException("Email service is not configured. Set MAIL_USERNAME/MAIL_PASSWORD or SPRING_MAIL_USERNAME/SPRING_MAIL_PASSWORD.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject(resetMailSubject);

        String safeName = (fullName == null || fullName.isBlank()) ? "User" : fullName.trim();
        message.setText("""
                Hello %s,

                You requested to reset your password.
                Verification code: %s

                This code expires in %d minute(s).
                If you did not request this, please ignore this email.
                """.formatted(safeName, verificationCode, codeExpirationMinutes));

        try {
            mailSender.send(message);
        } catch (MailAuthenticationException ex) {
            log.error("Mail authentication failed while sending reset code to {}: {}", toEmail, ex.getMessage());
            throw new EmailDeliveryException("Email service authentication failed. Check your SMTP username/password (App Password for Gmail).");
        } catch (MailException ex) {
            log.error("Failed to send password reset email to {}: {}", toEmail, ex.getMessage());
            throw new EmailDeliveryException("Cannot send verification email now. Please try again later.");
        }
    }

    private void cleanupExpiredSessions() {
        long now = Instant.now().toEpochMilli();
        passwordResetSessions.entrySet().removeIf(entry -> {
            PasswordResetSession session = entry.getValue();
            boolean codeExpired = session.codeHash() != null && now > session.codeExpiresAt();
            boolean tokenExpired = session.resetToken() != null && now > session.tokenExpiresAt();
            return codeExpired || tokenExpired;
        });
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new RuntimeException("Email is required");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private record PasswordResetSession(
            String codeHash,
            long codeExpiresAt,
            String resetToken,
            long tokenExpiresAt,
            int failedCodeAttempts,
            long nextResendAllowedAt
    ) {
    }
}

