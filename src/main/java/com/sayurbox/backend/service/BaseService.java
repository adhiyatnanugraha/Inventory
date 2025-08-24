package com.sayurbox.backend.service;

import com.sayurbox.backend.config.PropertyConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.text.DateFormat;
import java.text.SimpleDateFormat;

public abstract class BaseService {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	protected final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	@Autowired
	protected PropertyConfig propertyConfig;

	@Value("${oss.oms.url}")
	protected String ossOmsUrl;

	@Value("${oss.wms.url}")
	protected String ossWmsUrl;

	@Value("${oss.dms.url}")
	protected String ossDmsUrl;

	@Value("${wms.api.url}")
	protected String wmsApiUrl;

	@Value("${oss.sync.url}")
	protected String ossSyncUrl;

	@Value("${supplier.default.name}")
	protected String supplierDefaultName;

	@Value("${supplier.default.uuid}")
	protected String supplierDefaultUuid;

	@Value("${slack.channel.id}")
	protected String slackChannelId;

	@Value("${slack.bot.token}")
	protected String slackBotToken;

	protected float getElapsedSeconds(long start, long end) {
		float diff = (float) end - (float) start;
		return diff / 1000;
	}
}
