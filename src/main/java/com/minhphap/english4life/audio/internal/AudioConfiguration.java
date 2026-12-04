package com.minhphap.english4life.audio.internal;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties({AzureSpeechProperties.class, AudioStorageProperties.class, TtsQuotaProperties.class})
class AudioConfiguration {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
