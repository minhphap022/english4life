package com.minhphap.english4life.audio;

public interface AudioGenerator {
    byte[] generate(String text, AudioSpeed speed);
    String voiceName();
}
