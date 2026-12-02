package com.minhphap.english4life.audio.internal;

class AudioStorageException extends RuntimeException {
    AudioStorageException(String message) {
        super(message);
    }

    AudioStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
