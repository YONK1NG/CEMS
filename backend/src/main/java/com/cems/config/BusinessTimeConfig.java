package com.cems.config;

import com.cems.common.time.BusinessClock;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BusinessTimeConfig {
    @Bean
    public Clock clock() { return Clock.systemUTC(); }
    @Bean
    public BusinessClock businessClock(Clock clock) { return new BusinessClock(clock); }
}
