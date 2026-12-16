package com.minhphap.english4life.audio.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.tts.azure")
public record AzureSpeechProperties(String region, String key, String voice, String slowRate,
                                    Duration connectTimeout, Duration readTimeout) {
}
