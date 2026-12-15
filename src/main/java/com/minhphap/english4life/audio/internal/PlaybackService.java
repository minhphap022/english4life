package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioGenerator;
import com.minhphap.english4life.audio.AudioSpeed;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
class PlaybackService {
    private final AudioAssetRepository assets;
    private final AudioStorage storage;
    private final AudioGenerator generator;

    PlaybackService(AudioAssetRepository assets, AudioStorage storage, AudioGenerator generator) {
        this.assets = assets;
        this.storage = storage;
        this.generator = generator;
    }

    Resource loadAudio(Long sentenceId, AudioSpeed speed) {
        String voiceName = generator.voiceName();
        AudioAsset asset = assets.findBySentenceIdAndSpeedAndVoiceName(sentenceId, speed, voiceName)
                .orElseThrow(()-> new AudioNotFoundException(sentenceId, speed));

        return storage.load(asset.getStoragePath());
    }
}
