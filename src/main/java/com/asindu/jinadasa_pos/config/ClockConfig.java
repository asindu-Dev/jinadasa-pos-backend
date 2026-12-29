package com.asindu.jinadasa_pos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;

@Configuration
public class ClockConfig {
    /** Milliseconds match the DATETIME(3) columns, so times are never rounded into the next day. */
    @Bean
    Clock clock() {
        return Clock.tick(Clock.system(ZoneId.of("Asia/Colombo")), Duration.ofMillis(1));
    }
}
