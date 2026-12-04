package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioSpeed;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "audio_assets")
class AudioAsset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sentence_id", nullable = false)
    private Long sentenceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AudioSpeed speed;

    @Column(name = "voice_name", nullable = false)
    private String voiceName;

    @Column(name = "storage_path", nullable = false)
    private String storagePath;

    @Column(name = "char_count", nullable = false)
    private int charCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AudioAsset() {
    }

    AudioAsset(Long sentenceId, AudioSpeed speed, String voiceName, String storagePath, int charCount) {
        this.sentenceId = sentenceId;
        this.speed = speed;
        this.voiceName = voiceName;
        this.storagePath = storagePath;
        this.charCount = charCount;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getSentenceId() {
        return sentenceId;
    }

    public AudioSpeed getSpeed() {
        return speed;
    }

    public String getVoiceName() {
        return voiceName;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public int getCharCount() {
        return charCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
