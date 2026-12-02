package com.minhphap.english4life.audio.internal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalFIleAudioStorageTest {
    @TempDir
    Path tempDir;

    LocalFileAudioStorage storage;

    // Khoi taoj LocalFileAudioStorage moi tro vao thu muc tam tempDir truoc moi test case
    @BeforeEach
    void setUp() {
        storage = new LocalFileAudioStorage(new AudioStorageProperties(tempDir.toString()));
    }
    @Test
    void savesAndLoadsAFile() throws Exception {
        storage.save("sentences/1/normal.mp3", new byte[]{1, 2, 3});

        assertThat(storage.load("sentences/1/normal.mp3").getContentAsByteArray())
                .containsExactly(1, 2, 3);
    }

    @Test
    void overwritesAnExistingFile() throws Exception {
        storage.save("a.mp3", new byte[]{1});
        storage.save("a.mp3", new byte[]{9, 9});

        assertThat(storage.load("a.mp3").getContentAsByteArray()).containsExactly(9, 9);
    }

    @Test
    void rejectsPathsOutsideTheRoot() {
        assertThatThrownBy(() -> storage.save("../evil.mp3", new byte[]{1}))
                .isInstanceOf(AudioStorageException.class);
    }

    @Test
    void failsWhenFileDoesNotExist() {
        assertThatThrownBy(() -> storage.load("missing.mp3"))
                .isInstanceOf(AudioStorageException.class);
    }
}
