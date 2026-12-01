package com.minhphap.english4life.content;

import java.util.List;

public interface SentenceCatalog {
    List<SentenceSummary> findByPublishedLesson(Long lessonId);
}
