package com.baeae.seulseul.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableJpaAuditing
public class JpaConfig {

    private static final String SEOUL_ZONE = "Asia/Seoul";

    @Bean
    public Clock clock() {
        ZoneId zoneId = ZoneId.of(SEOUL_ZONE);

        return Clock.system(zoneId);

    }

}
