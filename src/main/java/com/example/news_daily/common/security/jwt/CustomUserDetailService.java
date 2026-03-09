package com.example.news_daily.common.security.jwt;

import com.example.news_daily.user.repository.UserRepository;
import com.example.news_daily.user.entity.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        String lookup = username == null ? "" : username.trim();
        com.example.news_daily.user.entity.User user = userRepository.findByEmailIgnoreCase(lookup)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + lookup));

        return User.withUsername(user.getEmail())
                .password(user.getPassword() == null ? "" : user.getPassword())
                .authorities("ROLE_" + (user.getRole() == null ? Role.USER.name() : user.getRole().name()))
                .build();
    }
}

