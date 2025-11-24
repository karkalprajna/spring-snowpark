package com.example.snowpark.config;

import com.snowflake.snowpark_java.Session;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "snowflake")
public class SnowparkSessionConfig {
    @Value("${snowflake.url}")
    private String url;
    @Value("${snowflake.user}")
    private String user;
    @Value("${snowflake.password}")
    private String password;
    @Value("${snowflake.warehouse}")
    private String warehouse;
    @Value("${snowflake.database}")
    private String database;
    @Value("${snowflake.schema}")
    private String schema;

    @Bean
    public Session snowflakeSession() {
        Map<String, String> properties = new HashMap<>();
        properties.put("URL", url);
        properties.put("USER", user);
        properties.put("PASSWORD", password);
        properties.put("WAREHOUSE", warehouse);
        properties.put("DB", database);
        properties.put("SCHEMA", schema);

        return Session.builder().configs(properties).create();
    }

}
