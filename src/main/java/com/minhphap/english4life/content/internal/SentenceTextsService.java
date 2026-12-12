package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.SentenceText;
import com.minhphap.english4life.content.SentenceTexts;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
@Transactional(readOnly = true)
class SentenceTextsService implements SentenceTexts {
    private final SentenceRepository sentences;

    SentenceTextsService(SentenceRepository sentences) {
        this.sentences = sentences;
    }

    @Override
    public List<SentenceText> findByLesson(Long lessonId) {
        return sentences.findByLessonIdOrderByPosition(lessonId).stream()
                .map(s -> new SentenceText(s.getId(), s.getTextEn()))
                .toList();
    }
}
