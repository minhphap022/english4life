package com.minhphap.english4life.audio.internal;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Component
class LocalFileAudioStorage implements AudioStorage{
    private final Path root;

    LocalFileAudioStorage(AudioStorageProperties props) {
        this.root = Path.of(props.dir()).toAbsolutePath().normalize();
    }

    @Override
    public void save(String path, byte[] data) {
        Path target = resolve(path);
        try {
            Files.createDirectories(target.getParent());
            Path temp = Files.createTempFile(target.getParent(), "audio-", ".tmp");
            Files.write(temp, data);
            Files.move(temp, target,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new AudioStorageException("Cannot save audio file " + path, e);
        }
    }

    @Override
    public Resource load(String path) {
        Path file = resolve(path);
        if (!Files.isReadable(file)) {
            throw new AudioStorageException("Audio file not found: " + path);
        }
        return new FileSystemResource(file);
    }

    private Path resolve(String path) {
        Path target = root.resolve(path).normalize();
        if (!target.startsWith(root)) {
            throw new AudioStorageException("Illegal storage path: " + path);
        }
        return target;
    }
}
