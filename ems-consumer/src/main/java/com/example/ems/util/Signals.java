package com.example.ems.util;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class Signals {
	@PostConstruct
	public void init() {
		Runtime.getRuntime().addShutdownHook(new Thread(() -> log.info("JVM shutting down, stopping schedulers.")));
	}
}