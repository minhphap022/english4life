package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioGenerator;
import com.minhphap.english4life.audio.AudioSpeed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class PlaybackServiceTest {
    private static final String VOICE = "en-US-EmmaNeural";
    private static final String PATH = "sentences/5/slow-en-US-EmmaNeural.mp3";

    AudioAssetRepository assets = mock(AudioAssetRepository.class);
    AudioStorage storage = mock(AudioStorage.class);
    AudioGenerator generator = mock(AudioGenerator.class);
    PlaybackService service = new PlaybackService(assets, storage, generator);

    @BeforeEach
    void setUp() {
        when(generator.voiceName()).thenReturn(VOICE);
    }

    @Test
    void returnsResourceWhenAssetExists() {
        AudioAsset asset = new AudioAsset(5L, AudioSpeed.SLOW, VOICE, PATH, 22);
        Resource file = new ByteArrayResource(new byte[]{1});
        when(assets.findBySentenceIdAndSpeedAndVoiceName(5L, AudioSpeed.SLOW, VOICE))
                .thenReturn(Optional.of(asset));
        when(storage.load(PATH)).thenReturn(file);

        assertThat(service.loadAudio(5L, AudioSpeed.SLOW)).isSameAs(file);
    }

    @Test
    void throwsNotFoundWhenNoAsset() {
        when(assets.findBySentenceIdAndSpeedAndVoiceName(5L, AudioSpeed.NORMAL, VOICE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadAudio(5L, AudioSpeed.NORMAL))
                .isInstanceOf(AudioNotFoundException.class);
        verifyNoInteractions(storage);
    }

    @Test
    void propagatesStorageExceptionWhenFileMissing() {
        AudioAsset asset = new AudioAsset(5L, AudioSpeed.SLOW, VOICE, PATH, 22);
        when(assets.findBySentenceIdAndSpeedAndVoiceName(5L, AudioSpeed.SLOW, VOICE))
                .thenReturn(Optional.of(asset));
        when(storage.load(PATH)).thenThrow(new AudioStorageException("Audio file not found: " + PATH));

        assertThatThrownBy(() -> service.loadAudio(5L, AudioSpeed.SLOW))
                .isInstanceOf(AudioStorageException.class);
    }
}
