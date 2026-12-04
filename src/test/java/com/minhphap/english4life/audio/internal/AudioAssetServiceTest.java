package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioGenerator;
import com.minhphap.english4life.audio.AudioQuotaExceededException;
import com.minhphap.english4life.audio.AudioSpeed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

import javax.sound.midi.VoiceStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AudioAssetServiceTest {
    private static final String VOICE = "en-US-EmmaNeural";
    private static final String TEXT = "Hello, can I help you?";

    AudioGenerator generator = mock(AudioGenerator.class);
    AudioStorage storage = mock(AudioStorage.class);
    AudioAssetRepository assets = mock(AudioAssetRepository.class);
    Clock clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC);
    AudioAssetService service;

    @BeforeEach
    void setUp() {
        service = new AudioAssetService(generator, storage, assets, new TtsQuotaProperties(400_000), clock);
        when(generator.voiceName()).thenReturn(VOICE);
        when(assets.findBySentenceIdAndSpeedAndVoiceName(5L, AudioSpeed.NORMAL, VOICE))
                .thenReturn(Optional.empty());
        when(assets.sumCharCountSince(any())).thenReturn(0L);
        when(assets.save(any(AudioAsset.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void returnsTheExistingAssetWithoutCallingAzure() {
        AudioAsset existing = new AudioAsset(5L, AudioSpeed.NORMAL, VOICE, "x.mp3", 22);
        when(assets.findBySentenceIdAndSpeedAndVoiceName(5L, AudioSpeed.NORMAL, VOICE))
                .thenReturn(Optional.of(existing));

        assertThat(service.ensureAudio(5L, TEXT, AudioSpeed.NORMAL)).isSameAs(existing);
        verify(generator, never()).generate(any(), any());
    }

    @Test
    void generatesStoresAndThenSavesTheRow() {
        byte[] audio = {1, 2, 3};
        when(generator.generate(TEXT, AudioSpeed.NORMAL)).thenReturn(audio);

        service.ensureAudio(5L, TEXT, AudioSpeed.NORMAL);

        verify(storage).save("sentences/5/normal-en-US-EmmaNeural.mp3", audio);
        ArgumentCaptor<AudioAsset> saved = ArgumentCaptor.forClass(AudioAsset.class);
        verify(assets).save(saved.capture());
        assertThat(saved.getValue().getStoragePath()).isEqualTo("sentences/5/normal-en-US-EmmaNeural.mp3");
        assertThat(saved.getValue().getCharCount()).isEqualTo(TEXT.length());
    }

    @Test
    void refusesWhenTheMonthlyLimitWouldBeExceeded() {
        when(assets.sumCharCountSince(any())).thenReturn(399_990L);

        assertThatThrownBy(() -> service.ensureAudio(5L, TEXT, AudioSpeed.NORMAL))
                .isInstanceOf(AudioQuotaExceededException.class);

        verify(generator, never()).generate(any(), any());
    }

    @Test
    void doesNotSaveARowWhenTheFileCannotBeStored() {
        when(generator.generate(TEXT, AudioSpeed.NORMAL)).thenReturn(new byte[] {1});
        org.mockito.Mockito.doThrow(new AudioStorageException("disk full"))
                .when(storage).save(any(), any());

        assertThatThrownBy(() -> service.ensureAudio(5L, TEXT, AudioSpeed.NORMAL))
                .isInstanceOf(AudioStorageException.class);

        verify(assets, never()).save(any(AudioAsset.class));
    }

    @Test
    void returnsTheWinnersRowWhenTwoRequestsRaceForTheSameAudio() {
        AudioAsset winner = new AudioAsset(5L, AudioSpeed.NORMAL, VOICE, "w.mp3", 22);
        when(generator.generate(TEXT, AudioSpeed.NORMAL)).thenReturn(new byte[] {1});
        when(assets.findBySentenceIdAndSpeedAndVoiceName(5L, AudioSpeed.NORMAL, VOICE))
                .thenReturn(Optional.empty(), Optional.of(winner));
        when(assets.save(any(AudioAsset.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThat(service.ensureAudio(5L, TEXT, AudioSpeed.NORMAL)).isSameAs(winner);
    }
}
