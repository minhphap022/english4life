package com.minhphap.english4life.audio.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.audio.storage")
public record AudioStorageProperties(String dir) {
}
