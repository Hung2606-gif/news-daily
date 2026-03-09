package com.example.news_daily;

import com.example.news_daily.common.security.oauth2.CustomOAuth2UserService;
import com.example.news_daily.common.security.oauth2.OAuth2LoginSuccessHandler;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

@SpringBootTest
class NewsDailyApplicationTests {

    @MockBean
    private CustomOAuth2UserService oAuth2UserService;

    @MockBean
    private OAuth2LoginSuccessHandler successHandler;

    @MockBean
    private JavaMailSender mailSender;

    @Test
    void contextLoads() {
    }
}
