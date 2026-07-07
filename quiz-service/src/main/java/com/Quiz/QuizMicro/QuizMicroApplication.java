package com.Quiz.QuizMicro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.Quiz.QuizMicro.feign")
public class QuizMicroApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuizMicroApplication.class, args);
	}

}
