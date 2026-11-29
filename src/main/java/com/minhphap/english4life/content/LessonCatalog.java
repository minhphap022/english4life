package com.minhphap.english4life.content;

import java.util.List;

public interface LessonCatalog {
    List<LessonSummary> findPublishedByTopic(Long topicId);
}
