package com.sayurbox.backend.config;

import java.util.Arrays;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sayurbox.backend.service.OssService;
import com.sayurbox.backend.service.UserSessionServiceV2;

import static com.sayurbox.backend.util.Constants.*;

@Configuration
//@ConfigurationProperties(prefix = "config.slf4jfilter")
public class SessionValidationFilterConfiguration {

    private static final String SLASH_ALL = "/*";

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Bean(name = "sessionValidationFilter")
    public FilterRegistrationBean servletRegistrationBean(UserSessionServiceV2 userSessionService, OssService ossService) {
        final var registrationBean = new FilterRegistrationBean();
        final var sessionValidationFilter = new SessionValidationFilter(userSessionService,
                ossService);
        registrationBean.setFilter(sessionValidationFilter);
        registrationBean.setOrder(3);
        registrationBean.setUrlPatterns(Arrays.asList(
                OSS_CONTROLLER_URL + SLASH_ALL,
                INVENTORY_CONTROLLER_URL + SLASH_ALL,
                STOCKTAKE_CONTROLLER_URL + SLASH_ALL,
                STOCKMOVEMENT_CONTROLLER_URL + SLASH_ALL,
                STOCKTTRANSFER_CONTROLLER_URL + SLASH_ALL,
                OUTBOUND_CONTROLLER_URL + SLASH_ALL,
                WASTE_CONTROLLER_URL + SLASH_ALL,
                REPACK_CONTROLLER_URL + SLASH_ALL,
                STORAGECONTAINER_CONTROLLER_URL + SLASH_ALL,
                STORAGEPALLET_CONTROLLER_URL + SLASH_ALL,
                STORAGESHELF_CONTROLLER_URL + SLASH_ALL,
                ASSET_CONTROLLER_URL + SLASH_ALL,
                MOVEMENT_SCAN_CONTROLLER_URL + SLASH_ALL,
                USERMANAGEMENT_CONTROLLER_URL + SLASH_ALL
        ));
        return registrationBean;
    }
}
