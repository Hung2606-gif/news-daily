package com.example.news_daily.common.security.oauth2;

import com.example.news_daily.user.entity.Role;
import com.example.news_daily.user.entity.User;
import com.example.news_daily.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {

        OAuth2User oAuth2User = super.loadUser(userRequest);

        String email = oAuth2User.getAttribute("email");
        String fullName = oAuth2User.getAttribute("name");

        if (email != null) {
            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
            User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                    .orElseGet(() -> User.builder()
                            .email(normalizedEmail)
                            .role(Role.USER)
                            .build());

            if (user.getEmail() == null || !user.getEmail().equals(normalizedEmail)) {
                user.setEmail(normalizedEmail);
            }

            if (fullName != null && !fullName.isBlank()) {
                user.setFullName(fullName);
            }
            if (user.getRole() == null) {
                user.setRole(Role.USER);
            }

            userRepository.save(user);
        }

        return oAuth2User;
    }
}

