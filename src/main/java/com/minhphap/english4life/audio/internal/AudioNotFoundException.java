package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioSpeed;

class AudioNotFoundException extends RuntimeException {
    AudioNotFoundException(Long sentenceId, AudioSpeed speed) {
        super("No %s audio for sentence %d".formatted(speed, sentenceId));
    }
}
