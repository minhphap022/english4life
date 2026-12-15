package com.minhphap.english4life.audio.internal;


import com.minhphap.english4life.audio.AudioSpeed;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
class AudioController {
    private static final MediaType AUDIO_MPEG = MediaType.parseMediaType("audio/mpeg");

    private final PlaybackService playback;

    AudioController(PlaybackService playback) {
        this.playback = playback;
    }

    @GetMapping("/api/sentences/{sentenceId}/audio")
    ResponseEntity<Resource> play(@PathVariable Long sentenceId,
                                  @RequestParam(defaultValue = "NORMAL")
                                  AudioSpeed speed) {
        Resource audio = playback.loadAudio(sentenceId,speed);
        return ResponseEntity.ok().contentType(AUDIO_MPEG).body(audio);
    }
}
