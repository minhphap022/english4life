package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioSpeed;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface AudioAssetRepository extends JpaRepository<AudioAsset, Long> {
    Optional<AudioAsset> findBySentenceIdAndSpeedAndVoiceName(
            Long sentenceId, AudioSpeed speed, String voiceName
    );
}
