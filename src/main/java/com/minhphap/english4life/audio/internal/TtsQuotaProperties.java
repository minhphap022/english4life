package com.minhphap.english4life.audio.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.tts.quota")
public record TtsQuotaProperties(long monthlyCharLimit) {
}
