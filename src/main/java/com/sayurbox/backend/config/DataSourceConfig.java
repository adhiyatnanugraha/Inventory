package com.sayurbox.backend.config;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    public DataSource dataSource(Environment env) {
        DataSourceBuilder<?> dataSourceBuilder = DataSourceBuilder.create();
        var envDB = Boolean.valueOf(env.getProperty("config.use.environmentVariables.db"));
        // check .properties to use environment variables or not. see readme.md for env details

        String className = env.getProperty("spring.datasource.driver-class-name");
        String url = env.getProperty("spring.datasource.url");
        String userName = env.getProperty("spring.datasource.username");
        String password = env.getProperty("spring.datasource.password");
        if (Boolean.TRUE.equals(envDB)) {
            className = System.getenv("INV_DB_CLASSNAME");
            url = System.getenv("INV_DB_DATASOURCE_URL");
            userName = System.getenv("INV_DB_USERNAME");
            password = System.getenv("INV_DB_PASSWORD");
        }

        dataSourceBuilder.driverClassName(className);
        dataSourceBuilder.url(url);
        dataSourceBuilder.username(userName);
        dataSourceBuilder.password(password);
        return dataSourceBuilder.build();
    }
}
