package com.example.news_daily;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NewsDailyApplication {

	public static void main(String[] args) {
		SpringApplication.run(NewsDailyApplication.class, args);
	}

}

