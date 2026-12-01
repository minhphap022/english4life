package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.LessonNotFoundException;
import com.minhphap.english4life.content.SentenceCatalog;
import com.minhphap.english4life.content.SentenceSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
class SentenceCatalogService implements SentenceCatalog {
    private final LessonRepository lessons;
    private final SentenceRepository sentences;

    SentenceCatalogService(LessonRepository lessons, SentenceRepository sentences) {
        this.lessons = lessons;
        this.sentences = sentences;
    }

    @Override
    public List<SentenceSummary> findByPublishedLesson(Long lessonId) {
        if (!lessons.existsByIdAndStatus(lessonId, LessonStatus.PUBLISHED)) {
            throw new LessonNotFoundException(lessonId);
        }
        return sentences.findByLessonIdOrderByPosition(lessonId).stream()
                .map(s -> new SentenceSummary(s.getId(), s.getPosition(), s.getMeaningVi()))
                .toList();
    }
}
