package com.learnkafka.library_events_consumer_v2.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Ensure an ObjectMapper bean is available for components that require it.
 * Spring Boot usually auto-configures this, but defining it here makes the
 * bean explicit and avoids missing-bean issues when auto-configuration does not
 * run (e.g. in some test or custom bootstrap scenarios).
 */
@Configuration
public class ObjectMapperConfig {

    @Bean
    public ObjectMapper objectMapper() {
        // Create a plain ObjectMapper to avoid depending on a Jackson2ObjectMapperBuilder bean
        // which may not be available in some minimal bootstraps/tests. If you need custom
        // configuration (modules, date formats), register them here or inject a builder when
        // available.
        return new ObjectMapper();
    }
}
