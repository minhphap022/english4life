package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioGenerator;
import com.minhphap.english4life.audio.AudioQuotaExceededException;
import com.minhphap.english4life.audio.AudioSpeed;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Optional;

@Service
class AudioAssetService {
    private final AudioGenerator generator;
    private final AudioStorage storage;
    private final AudioAssetRepository assets;
    private final TtsQuotaProperties quota;
    private final Clock clock;

    public AudioAssetService(AudioGenerator generator, AudioStorage storage, AudioAssetRepository assets, TtsQuotaProperties quota, Clock clock) {
        this.generator = generator;
        this.storage = storage;
        this.assets = assets;
        this.quota = quota;
        this.clock = clock;
    }

    AudioAsset ensureAudio(Long sentenceId, String text, AudioSpeed speed) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text must not be blank");
        }
        String voice = generator.voiceName();

        Optional<AudioAsset> existing = assets.findBySentenceIdAndSpeedAndVoiceName(sentenceId, speed, voice);
        if (existing.isPresent()) {
            return existing.get();
        }

        checkQuota(text.length());

        byte[] audio = generator.generate(text, speed);
        String path = "sentences/%d/%s-%s.mp3".formatted(sentenceId, speed.name().toLowerCase(Locale.ROOT), voice);
        storage.save(path, audio);

        try {
            return assets.save(new AudioAsset(sentenceId, speed, voice, path, text.length()));
        } catch (DataIntegrityViolationException e) {
            return assets.findBySentenceIdAndSpeedAndVoiceName(sentenceId, speed, voice)
                    .orElseThrow(()-> e);
        }
    }

    private void checkQuota(int needed) {
        Instant monthStart = YearMonth.now(clock).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        long used = assets.sumCharCountSince(monthStart);
        if (used + needed > quota.monthlyCharLimit()) {
            throw new AudioQuotaExceededException(used, needed, quota.monthlyCharLimit());
        }
    }
}
