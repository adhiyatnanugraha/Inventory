package com.sayurbox.backend.config;

//@Configuration
//@org.springframework.boot.context.properties.ConfigurationProperties(prefix = "config.slf4jfilter")
public class Slf4jMDCFilterConfiguration {

    public static final String DEFAULT_RESPONSE_TOKEN_HEADER = "Response_Token";
    public static final String DEFAULT_MDC_UUID_TOKEN_KEY = "Slf4jMDCFilter.UUID";

    private String responseHeader = DEFAULT_RESPONSE_TOKEN_HEADER;
    private String mdcTokenKey = DEFAULT_MDC_UUID_TOKEN_KEY;
    private String requestHeader = null;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @org.springframework.context.annotation.Bean(name = "slf4jMDCFilter")
    public org.springframework.boot.web.servlet.FilterRegistrationBean servletRegistrationBean() {
        final var registrationBean = new org.springframework.boot.web.servlet.FilterRegistrationBean();
        final var log4jMDCFilterFilter = new Slf4jMDCFilter(responseHeader, mdcTokenKey, requestHeader);
        registrationBean.setFilter(log4jMDCFilterFilter);
        registrationBean.setOrder(2);
        return registrationBean;
    }
}
