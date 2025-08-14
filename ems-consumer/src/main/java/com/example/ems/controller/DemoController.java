package com.example.ems.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/demo")
@RequiredArgsConstructor
public class DemoController {
	private final StringRedisTemplate stringRedisTemplate;
	@Value("${app.queue-prefix}")
	private String queuePrefix;
	@Value("${app.device-type}")
	private String deviceType;
	@Value("${app.device-cache-prefix}")
	private String deviceCachePrefix;

	@PostMapping(value = "/lpush", consumes = MediaType.APPLICATION_JSON_VALUE)
	public String pushQueue(@RequestBody String rawJson) {
		String key = queuePrefix + deviceType;
		Long len = stringRedisTemplate.opsForList().leftPush(key, rawJson);
		return "LPUSH => length=" + len;
	}

	@PostMapping(value = "/cache", consumes = MediaType.APPLICATION_JSON_VALUE)
	public String setCache(@RequestBody Map<String, String> payload) {
		// payload expects: {"client_id":"...","field":"1982","value":"db:133:相电压UB1"}
		String clientId = payload.get("client_id");
		String field = payload.get("field");
		String value = payload.get("value");
		stringRedisTemplate.opsForHash().put(deviceCachePrefix + clientId, field, value);
		return "HSET => ok";
	}
}