package com.example.Edustat_bot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EdustatBotApplication {

	public static void main(String[] args) {
		SpringApplication.run(EdustatBotApplication.class, args);
	}

}
