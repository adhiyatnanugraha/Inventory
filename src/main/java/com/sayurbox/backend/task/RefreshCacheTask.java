package com.sayurbox.backend.task;

import com.sayurbox.backend.service.OssService;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
public class RefreshCacheTask {
	private static final Logger LOGGER = LoggerFactory.getLogger(RefreshCacheTask.class);

	@Autowired
	private OssService ossService;


	@Scheduled(fixedDelayString = "${cachereload.in.millisec}")
	@SchedulerLock(name = "RefreshCacheTask-scheduleFixedDelayTask", lockAtMostFor = "3300000")
	public void scheduleFixedDelayTask() {
		ossService.reloadCache();
		LOGGER.info("Start Refresh Cache Task");
	}

	@Scheduled(fixedDelayString = "${cachereload.in.millisec}")
	@SchedulerLock(name = "RefreshUserCacheTask-refreshedUserCacheTask", lockAtMostFor = "12000000")
	public void refreshedUserCacheTask() {
		ossService.reloadInvUserCache();;
		LOGGER.info("Start Refresh inv user Cache Task");
	}
}
