package com.example.ems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EmsConsumerApplication {
	public static void main(String[] args) {
		SpringApplication.run(EmsConsumerApplication.class, args);
	}
}