package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioSpeed;
import com.minhphap.english4life.content.LessonPublished;
import com.minhphap.english4life.content.SentenceText;
import com.minhphap.english4life.content.SentenceTexts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Component
class LessonPublishedListener {
    private static final Logger log = LoggerFactory.getLogger(LessonPublishedListener.class);
    private final SentenceTexts texts;
    private final AudioAssetService audio;

    public LessonPublishedListener(SentenceTexts texts, AudioAssetService audio) {
        this.texts = texts;
        this.audio = audio;
    }

    @Async
    @TransactionalEventListener
    void on(LessonPublished event) {
        List<SentenceText> sentences = texts.findByLesson(event.lessonId());
        log.info("Generating audio for lesson {} ({} sentences)", event.lessonId(), sentences.size());
        for (SentenceText sentence : sentences) {
            for (AudioSpeed speed : AudioSpeed.values()) {
                audio.ensureAudio(sentence.sentenceId(), sentence.textEn(), speed);
            }
        }
        log.info("Audio ready for lesson {}", event.lessonId());
    }
}
