package com.minhphap.english4life.audio.internal;

import org.springframework.core.io.Resource;

interface AudioStorage {
    void save(String path, byte[] data);
    Resource load(String path);
}
