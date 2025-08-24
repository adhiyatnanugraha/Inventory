package com.sayurbox.backend.service;

import com.sayurbox.backend.persistence.repository.RedisUserSessionRepositoryV2;
import com.sayurbox.backend.util.UserInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserSessionServiceV2 extends BaseService {
	@Autowired
	private RedisUserSessionRepositoryV2 userSessionRepository;
	
	public Long getUserSessionTimeoutInSec() {
		return userSessionRepository.getUserSessionTimeoutInSec();
	}

	public boolean addUserSession(String sessionId, UserInfo userInfo) {
		logger.info("Adding new user session in cache:{}", userInfo.getEmail());
		return userSessionRepository.addUserSession(sessionId, userInfo);
	}

	public Boolean checkUserSession(String sessionId) {
		logger.info("Checking user session in cache");
		return userSessionRepository.checkUserSession(sessionId);
	}

	public UserInfo getUserInfoForSession(String sessionId) {
		logger.info("Getting user info for session from cache");
		return userSessionRepository.getUserForSession(sessionId);
	}	
	
	public String getEmailForSession(String sessionId) {
		logger.info("Getting email for session from cache");
		var userInfo = userSessionRepository.getUserForSession(sessionId);
		if(userInfo == null)
			return null;
		return userInfo.getEmail();
	}
	
	public Boolean checkEmail(String email) {
		logger.info("Checking user email in cache:{}", email);
		return userSessionRepository.checkEmail(email);
	}

	public String getSessionForEmail(String email) {
		logger.info("Getting session for email from cache:{}", email);
		return userSessionRepository.getSessionForEmail(email);
	}
	
	public boolean deleteUserSession(String sessionId) {
		logger.info("Deleting user session from cache");
		return userSessionRepository.deleteUserSessionFromCache(sessionId);
	}

	public boolean deleteUserEmailFromCache(String email) {
		logger.info("Deleting user email from cache:{}", email);
		return userSessionRepository.deleteUserEmailFromCache(email);
	}
	
	public void checkConnection() {
		userSessionRepository.checkConnection();
	}
}
