package com.sayurbox.backend.service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService extends BaseService {
	@Autowired
	private RedisTemplate<String, Object> redisTemplate;
	
	@Autowired
	private StringRedisTemplate stringRedisTemplate;

	public Set<String> getAllKeys() {
		Set<String> keys1=redisTemplate.keys("*");
		Set<String> keys2=stringRedisTemplate.keys("*");
		
		keys1.addAll(keys2);
		return keys1;
	}
	
	public Object getValue(final String key) {
		logger.debug("Fetching from Redis for key:{}", key);
		return redisTemplate.opsForValue().get(key);
	}

	public Map<String, String> getValueFromCache(final String cache) {
		logger.debug("Fetching from Redis for key: {}", cache);
		return (Map<String, String>) redisTemplate.opsForValue().get(cache);
	}

	public String getKeyValueFromCache(final String key, final String cache) {
		try {
			logger.debug("Get value for key {} from cache {}", key, cache);
			Map<String, String> map = (Map<String, String>) redisTemplate.opsForValue().get(cache);
			return map != null ? map.get(key) : null;
		} catch (Exception e) {
			logger.debug("Error while getting key from cache:", e);
		}
		return null;
	}

	public void setValue(final String key, final Object value, Long timeout, TimeUnit unit) {
		logger.info("Setting in Redis for key:{}", key);
		redisTemplate.opsForValue().set(key, value);
		if (timeout != null) {
			redisTemplate.expire(key, timeout, unit);
		}
	}
	
	public boolean delete(final String key) {
		logger.info("Deleting key:{} from Redis", key);
		return redisTemplate.delete(key);
	}
}
