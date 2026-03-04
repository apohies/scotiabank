package com.scotiabank.students.config;

import io.r2dbc.h2.H2ConnectionConfiguration;
import io.r2dbc.h2.H2ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {

    @Bean
    public H2ConnectionFactory connectionFactory() {
        return new H2ConnectionFactory(
                H2ConnectionConfiguration.builder()
                        .inMemory("studentsdb")
                        .property("DB_CLOSE_DELAY", "-1")
                        .property("DB_CLOSE_ON_EXIT", "FALSE")
                        .build()
        );
    }
}