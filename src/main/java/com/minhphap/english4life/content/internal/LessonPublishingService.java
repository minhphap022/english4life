package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.LessonNotFoundException;
import com.minhphap.english4life.content.LessonPublished;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class LessonPublishingService {
    private final LessonRepository lessons;
    private final ApplicationEventPublisher events;

    public LessonPublishingService(LessonRepository lessons, ApplicationEventPublisher events) {
        this.lessons = lessons;
        this.events = events;
    }

    @Transactional
    void publish(Long lessonId) {
        Lesson lesson = lessons.findById(lessonId)
                .orElseThrow(() -> new LessonNotFoundException(lessonId));
        if (lesson.getStatus() == LessonStatus.PUBLISHED)
            return;

        lesson.publish();
        events.publishEvent(new LessonPublished(lessonId));
    }
}
