package com.minhphap.english4life.audio;

public class AudioQuotaExceededException extends AudioGenerationException {
    public AudioQuotaExceededException(long used, long needed, long limit) {
        super("Monthly TTS limit reached: used " + used + ", needed " + needed + ", limit " + limit);
    }
}
