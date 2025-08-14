package com.example.ems.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeviceCacheService {
	private final StringRedisTemplate stringRedisTemplate;

	@Value("${app.device-cache-prefix}")
	private String deviceCachePrefix;

	public String getPointTag(String clientId, Integer pointTableId) {
		String redisKey = deviceCachePrefix + clientId;
		return stringRedisTemplate.opsForHash().get(redisKey, String.valueOf(pointTableId)) instanceof String v ? v : null;
	}
}