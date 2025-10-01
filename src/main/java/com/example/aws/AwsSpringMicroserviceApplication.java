package com.example.aws;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AwsSpringMicroserviceApplication {
	public static void main(String[] args) {
		SpringApplication.run(AwsSpringMicroserviceApplication.class, args);
	}
}
