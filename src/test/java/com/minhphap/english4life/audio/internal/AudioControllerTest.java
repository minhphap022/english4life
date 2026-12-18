package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioSpeed;
import com.minhphap.english4life.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@WebMvcTest(AudioController.class)
@Import(SecurityConfig.class)
class AudioControllerTest {
    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    PlaybackService playback;

    @Test
    void returnsMp3AudioForValidSentenceAndSpeed() {
        byte[] bytes = {1, 2, 3};
        when(playback.loadAudio(5L, AudioSpeed.SLOW)).thenReturn(new ByteArrayResource(bytes));

        assertThat(mvc.get().uri("/api/sentences/5/audio?speed=SLOW"))
                .hasStatusOk()
                .hasContentTypeCompatibleWith(MediaType.parseMediaType("audio/mpeg"))
                .body().isEqualTo(bytes);
    }

    @Test
    void usesNormalSpeedWhenSpeedIsMissing() {
        when(playback.loadAudio(5L, AudioSpeed.NORMAL)).thenReturn(new ByteArrayResource(new byte[]{1}));

        assertThat(mvc.get().uri("/api/sentences/5/audio"))
                .hasStatusOk();
    }

    @Test
    void returns404ProblemDetailWhenAudioNotFound() {
        when(playback.loadAudio(99L, AudioSpeed.NORMAL))
                .thenThrow(new AudioNotFoundException(99L, AudioSpeed.NORMAL));

        assertThat(mvc.get().uri("/api/sentences/99/audio"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Audio not found");
    }

    @Test
    void returns400ProblemDetailForInvalidSpeed() {
        assertThat(mvc.get().uri("/api/sentences/5/audio?speed=FAST"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Invalid parameter");
    }
}
