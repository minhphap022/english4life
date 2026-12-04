package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioSpeed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

interface AudioAssetRepository extends JpaRepository<AudioAsset, Long> {
    Optional<AudioAsset> findBySentenceIdAndSpeedAndVoiceName(
            Long sentenceId, AudioSpeed speed, String voiceName
    );

    @Query("select coalesce(sum(a.charCount), 0L) from AudioAsset a where a.createdAt >= :since")
    long sumCharCountSince(@Param("since") Instant since);
}
