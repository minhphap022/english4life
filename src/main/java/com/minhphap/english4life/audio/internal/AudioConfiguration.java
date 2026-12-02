package com.minhphap.english4life.audio.internal;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({AzureSpeechProperties.class, AudioStorageProperties.class})
class AudioConfiguration {
}
