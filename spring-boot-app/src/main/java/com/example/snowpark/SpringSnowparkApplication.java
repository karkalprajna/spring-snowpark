package com.example.snowpark;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import com.snowflake.snowpark.Session;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
@ComponentScan(basePackages = "com.example.snowpark")
public class SpringSnowparkApplication {

    /*@Value("${snowflake.url}")
    private String snowflakeUrl;

    @Value("${snowflake.user}")
    private String snowflakeUser;

    @Value("${snowflake.password}")
    private String snowflakePassword;

    @Value("${snowflake.warehouse}")
    private String warehouse;

    @Value("${snowflake.database}")
    private String database;

    @Value("${snowflake.schema}")
    private String schema;

    @Bean
    public Session snowflakeSession() {
        Map<String, String> properties = new HashMap<>();
        properties.put("URL", snowflakeUrl);
        properties.put("USER", snowflakeUser);
        properties.put("PASSWORD", snowflakePassword);
        properties.put("WAREHOUSE", warehouse);
        properties.put("DB", database);
        properties.put("SCHEMA", schema);
        
        return Session.builder().configs(properties).create();
    }*/

    public static void main(String[] args) {
        SpringApplication.run(SpringSnowparkApplication.class, args);
    }
}
