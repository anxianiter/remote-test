package com.example.ems.consumer;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.example.ems.domain.ElectricMeterRecord;
import com.example.ems.dto.PointDTO;
import com.example.ems.dto.QueuePayload;
import com.example.ems.service.DeviceCacheService;
import com.example.ems.service.ElectricMeterRecordService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisListCommands;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisQueueConsumer {
	private final StringRedisTemplate stringRedisTemplate;
	private final ElectricMeterRecordService recordService;
	private final DeviceCacheService deviceCacheService;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Value("${app.queue-prefix}")
	private String queuePrefix;
	@Value("${app.device-type}")
	private String deviceType;
	@Value("${app.brpop-timeout-seconds}")
	private int brpopTimeoutSeconds;

	private static final Map<String, Integer> DEVICE_TYPE_MAPPINGS;
	static {
		Map<String, Integer> m = new HashMap<>();
		m.put("相电压UA1", 1);
		m.put("相电压UA2", 1);
		m.put("相电压UB1", 2);
		m.put("相电压UB2", 2);
		DEVICE_TYPE_MAPPINGS = Collections.unmodifiableMap(m);
	}

	@Scheduled(fixedDelay = 500)
	public void consumeLoop() {
		String queueName = queuePrefix + deviceType;
		try {
			List<String> res = brpop(queueName, brpopTimeoutSeconds);
			if (res == null || res.size() < 2) {
				return;
			}
			String payload = res.get(1);
			if (payload == null || payload.isEmpty()) {
				return;
			}

			QueuePayload qp = objectMapper.readValue(payload, QueuePayload.class);
			List<PointDTO> points = qp.getData();
			if (CollectionUtils.isEmpty(points)) {
				return;
			}

			String clientId = points.get(0).getClient_id();
			if (clientId == null || clientId.isEmpty()) {
				return;
			}

			Map<Integer, Aggregated> agg = new HashMap<>();
			for (PointDTO p : points) {
				Integer pointTableId = p.getPoint_table_id();
				String cacheVal = deviceCacheService.getPointTag(clientId, pointTableId);
				if (cacheVal == null || cacheVal.isEmpty()) {
					continue;
				}
				String[] arr = cacheVal.split(":", 3);
				if (arr.length < 3) {
					continue;
				}
				String tag = arr[2];
				Integer typeId = DEVICE_TYPE_MAPPINGS.get(tag);
				if (typeId == null) {
					continue;
				}

				Aggregated current = agg.computeIfAbsent(typeId, k -> new Aggregated());
				current.ecId = p.getEc_id();
				current.deviceId = parseLongSafe(p.getDevice_id());
				current.typeId = typeId;
				current.requestAt = LocalDateTime.now();

				if (tag.contains("1")) {
					current.first = p.getValue();
				} else if (tag.contains("2")) {
					current.second = p.getValue();
				}
			}

			if (agg.isEmpty()) {
				return;
			}

			List<ElectricMeterRecord> records = new ArrayList<>();
			for (Aggregated a : agg.values()) {
				ElectricMeterRecord r = new ElectricMeterRecord();
				r.setEcId(a.ecId == null ? "" : a.ecId);
				r.setDeviceId(a.deviceId == null ? 0L : a.deviceId);
				r.setTypeId(a.typeId == null ? 0 : a.typeId);
				r.setIsErr(0);
				r.setRequestAt(a.requestAt);
				r.setValue(new BigDecimal(String.format(Locale.ROOT, "%.6f", mergeToFloat(a.first, a.second))));
				records.add(r);
			}

			boolean ok = recordService.saveBatch(records);
			if (ok) {
				log.info("Saved {} electric meter records", records.size());
			}
		} catch (Exception e) {
			log.error("Consume error", e);
		}
	}

	private List<String> brpop(String key, int timeoutSeconds) {
		return stringRedisTemplate.execute((RedisCallback<List<String>>) connection -> {
			byte[] listKey = key.getBytes(StandardCharsets.UTF_8);
			List<byte[]> result = connection.listCommands().bRPop(timeoutSeconds, listKey);
			if (result == null || result.size() < 2) return null;
			return Arrays.asList(new String(result.get(0), StandardCharsets.UTF_8), new String(result.get(1), StandardCharsets.UTF_8));
		});
	}

	private static Long parseLongSafe(String s) {
		try { return s == null ? null : Long.parseLong(s); } catch (Exception e) { return null; }
	}

	private static float mergeToFloat(Integer first, Integer second) {
		int f = first == null ? 0 : first;
		int s = second == null ? 0 : second;
		int registerValue = (f << 16) | (s & 0xFFFF);
		int bits = registerValue;
		return Float.intBitsToFloat(bits);
	}

	private static class Aggregated {
		String ecId;
		Long deviceId;
		Integer typeId;
		Integer first;
		Integer second;
		LocalDateTime requestAt;
	}
}