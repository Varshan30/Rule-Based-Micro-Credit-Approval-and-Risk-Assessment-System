package com.microcredit.creditapprovalengine.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ApplicationConfig {

    @Bean
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }
}

