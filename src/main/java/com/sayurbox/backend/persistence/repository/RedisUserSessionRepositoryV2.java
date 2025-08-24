package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.config.InvConfig;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.PostConstruct;

import static com.sayurbox.backend.util.Constants.*;
import static java.util.concurrent.TimeUnit.MINUTES;

@Repository
@Slf4j
public class RedisUserSessionRepositoryV2 {

	@Autowired
	private InvConfig invConfig;

	@Autowired
	private RedisTemplate<String, Object> redisTemplate;

	@Autowired
	private StringRedisTemplate stringRedisTemplate;

	private Long userSessionTimeoutInMin = Constants.DEFAULT_SESSION_TIMEOUT_MIN;

	@PostConstruct
	private void setUserSessionTimeout() {
		if (invConfig.getConfigMap() != null && invConfig.getConfigMap().get(USER_SESSION_TIMEOUT) != null)
			userSessionTimeoutInMin = Long.valueOf(invConfig.getConfigMap().get(USER_SESSION_TIMEOUT));
	}
	
	public Long getUserSessionTimeoutInSec() {
		return userSessionTimeoutInMin * 60;
	}

	public boolean addUserSession(String sessionId, UserInfo userInfo) {
		boolean resp = redisTemplate.opsForValue().setIfAbsent(REDIS_USER_INFO_KEY_PREFIX + sessionId, userInfo,
				userSessionTimeoutInMin, MINUTES);
		if(resp)
			resp= stringRedisTemplate.opsForValue().setIfAbsent(REDIS_USER_EMAIL_KEY_PREFIX + userInfo.getEmail(), sessionId,
				userSessionTimeoutInMin, MINUTES);
		return resp;
	}

	public Boolean checkUserSession(String sessionId) {
		redisTemplate.expire(REDIS_USER_INFO_KEY_PREFIX + sessionId, userSessionTimeoutInMin, MINUTES);
		return redisTemplate.hasKey(REDIS_USER_INFO_KEY_PREFIX + sessionId);
	}

	public UserInfo getUserForSession(String sessionId) {
		Object userInfo = redisTemplate.opsForValue().get(REDIS_USER_INFO_KEY_PREFIX + sessionId);
		if (userInfo instanceof UserInfo) {
			UserInfo user = (UserInfo) userInfo;
			checkEmail(user.getEmail());
			return user;
		}
		else
			return null;
	}

	public Boolean checkEmail(String email) {
		stringRedisTemplate.expire(REDIS_USER_EMAIL_KEY_PREFIX + email, userSessionTimeoutInMin, MINUTES);
		return stringRedisTemplate.hasKey(REDIS_USER_EMAIL_KEY_PREFIX + email);
	}

	public String getSessionForEmail(String email) {
		String sessionId = stringRedisTemplate.opsForValue().get(REDIS_USER_EMAIL_KEY_PREFIX + email);
		if (sessionId != null)
			return sessionId;
		else
			return null;
	}

	public boolean deleteUserSessionFromCache(String sessionId) {
		var userInfo = getUserForSession(sessionId);
		if (userInfo == null) {
			log.info("Session to be deleted not present:{}", sessionId);
			return true;
		}
		boolean resp = redisTemplate.delete(REDIS_USER_INFO_KEY_PREFIX + sessionId);
		if(resp)
			resp = stringRedisTemplate.delete(REDIS_USER_EMAIL_KEY_PREFIX + userInfo.getEmail());
		return resp;
	}

	public boolean deleteUserEmailFromCache(String email) {
		var resp = false;
		String sessionId = getSessionForEmail(email);
		if (sessionId != null) {
			resp = stringRedisTemplate.delete(REDIS_USER_EMAIL_KEY_PREFIX + email);
			if (resp)
				resp = redisTemplate.delete(REDIS_USER_INFO_KEY_PREFIX + sessionId);
			else
				log.error("Key {} was not deleted from redis", REDIS_USER_INFO_KEY_PREFIX + sessionId);
		} else {
			log.error("No session with mail id {} exists", email);
		}
		if(Boolean.FALSE.equals(stringRedisTemplate.hasKey(REDIS_USER_EMAIL_KEY_PREFIX + email)))
			resp = true;
		return resp;
	}

	public void checkConnection() {
		stringRedisTemplate.hasKey(REDIS_USER_EMAIL_KEY_PREFIX);
	}
}
