package com.baeae.seulseul.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    private static final String SEOUL_ZONE = "Asia/Seoul";

    // 오늘 기준 며칠 남았는지
    @Bean
    public Clock clock() {
        ZoneId zoneId = ZoneId.of(SEOUL_ZONE);

        return Clock.system(zoneId);
    }

}
