package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioGenerationException;
import com.minhphap.english4life.audio.AudioSpeed;
import com.minhphap.english4life.content.LessonPublished;
import com.minhphap.english4life.content.SentenceText;
import com.minhphap.english4life.content.SentenceTexts;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class LessonPublishedLestenerTest {
    SentenceTexts texts = mock(SentenceTexts.class);
    AudioAssetService audio = mock(AudioAssetService.class);
    LessonPublishedListener listener = new LessonPublishedListener(texts, audio);

    @Test
    void generatesBothSpeedsForEverySentence() {
        when(texts.findByLesson(7L)).thenReturn(
                List.of(new SentenceText(1L, "Hello."), new SentenceText(2L, "Thank you.")));

        listener.on(new LessonPublished(7L));

        verify(audio).ensureAudio(1L, "Hello.", AudioSpeed.NORMAL);
        verify(audio).ensureAudio(1L, "Hello.", AudioSpeed.SLOW);
        verify(audio).ensureAudio(2L, "Thank you.", AudioSpeed.NORMAL);
        verify(audio).ensureAudio(2L, "Thank you.", AudioSpeed.SLOW);
        verifyNoMoreInteractions(audio);
    }

    @Test
    void letsTheFailureEscapeSoTheRegistryCanMarkItFailed() {
        when(texts.findByLesson(7L)).thenReturn(List.of(new SentenceText(1L, "Hello.")));
        doThrow(new AudioGenerationException("boom"))
                .when(audio).ensureAudio(eq(1L), any(), eq(AudioSpeed.NORMAL));

        assertThatThrownBy(() -> listener.on(new LessonPublished(7L)))
                .isInstanceOf(AudioGenerationException.class);
    }
}
