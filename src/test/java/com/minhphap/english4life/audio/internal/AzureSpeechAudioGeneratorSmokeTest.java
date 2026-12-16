package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioGenerationException;
import com.minhphap.english4life.audio.AudioSpeed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@EnabledIfEnvironmentVariable(named = "AZURE_SPEECH_KEY", matches = ".+")
class AzureSpeechAudioGeneratorSmokeTest {

    @Test
    void generatesNormalAndSlowAudio() throws Exception {
        var props = new AzureSpeechProperties(
                "eastasia", System.getenv("AZURE_SPEECH_KEY"), "en-US-EmmaNeural", "-30%", Duration.ofSeconds(3), Duration.ofSeconds(15));
        var generator = new AzureSpeechAudioGenerator(props);

        byte[] normal = generator.generate("Hello, can I help you?", AudioSpeed.NORMAL);
        byte[] slow = generator.generate("Hello, can I help you?", AudioSpeed.SLOW);

        Files.write(Path.of("target/smoke-normal.mp3"), normal);
        Files.write(Path.of("target/smoke-slow.mp3"), slow);

        assertThat(normal.length).isGreaterThan(1000);
        assertThat(slow.length).isGreaterThan(normal.length);
    }

    @Test
    void failsWithAudioGenerationExceptionWhenReadTimeoutIsTooShort() {
        var props = new AzureSpeechProperties(
                "eastasia", System.getenv("AZURE_SPEECH_KEY"), "en-US-EmmaNeural", "-30%",
                Duration.ofSeconds(3), Duration.ofMillis(1));
        var generator = new AzureSpeechAudioGenerator(props);

        assertThatThrownBy(() -> generator.generate("Hello", AudioSpeed.NORMAL))
                .isInstanceOf(AudioGenerationException.class)
                .hasMessageContaining("failed");
    }
}