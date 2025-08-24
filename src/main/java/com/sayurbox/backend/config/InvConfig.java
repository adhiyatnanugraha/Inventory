package com.sayurbox.backend.config;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.sayurbox.backend.persistence.domain.InvProperty;
import com.sayurbox.backend.persistence.repository.InvPropertiesRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import lombok.Data;

import javax.annotation.PostConstruct;

@Configuration
@Data
public class InvConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(InvConfig.class);

    @Autowired
    private InvPropertiesRepository invPropertiesRepository;
    private Map<String, String> configMap = null;

    @Bean
    public RestTemplate getRestTemplate() {
        var restTemplate = new RestTemplate();
        restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
        return restTemplate;
    }

    @PostConstruct
    public Map<String, String> loadConfig() {
        configMap = new ConcurrentHashMap<>();
        try {
            List<InvProperty> props = invPropertiesRepository.findAllActiveProperties();
            if (props != null) {
                props.forEach(obj -> configMap.put(obj.getName(), obj.getValue()));
            }
            LOGGER.info("INV configuration map: {}", configMap);
            return configMap;
        } catch (Exception e) {
            LOGGER.error("Exception while fetching properties from DB: {}.", e.getMessage());
            return Collections.emptyMap();
        }
    }

}
