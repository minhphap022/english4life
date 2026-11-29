package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.LessonCatalog;
import com.minhphap.english4life.content.LessonSummary;
import com.minhphap.english4life.content.TopicNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
class LessonCatalogService implements LessonCatalog {
    private final TopicRepository topics;
    private final LessonRepository lessons;

    LessonCatalogService(TopicRepository topics, LessonRepository lessons) {
        this.topics = topics;
        this.lessons = lessons;
    }

    @Override
    public List<LessonSummary> findPublishedByTopic(Long topicId) {
        if (!topics.existsById(topicId)) {
            throw new TopicNotFoundException(topicId);
        }
        return lessons.findByTopicIdAndStatusOrderByDisplayOrder(topicId, LessonStatus.PUBLISHED).stream()
                .map(l -> new LessonSummary(l.getId(), l.getTitle(), l.getDisplayOrder()))
                .toList();
    }
}
