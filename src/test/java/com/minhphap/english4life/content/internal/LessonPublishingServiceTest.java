package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.LessonNotFoundException;
import com.minhphap.english4life.content.LessonPublished;
import com.minhphap.english4life.content.Level;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class LessonPublishingServiceTest {
    LessonRepository lessons = mock(LessonRepository.class);
    ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
    LessonPublishingService service = new LessonPublishingService(lessons, events);

    Lesson draft() {
        return new Lesson(new Topic(Level.A1, "greetings", "Greetings", 1), "At a cafe", 1);
    }

    @Test
    void publishesADraftLessonAndEmitsOneEvent() {
        Lesson lesson = draft();
        when(lessons.findById(7L)).thenReturn(Optional.of(lesson));

        service.publish(7L);

        assertThat(lesson.getStatus()).isEqualTo(LessonStatus.PUBLISHED);
        verify(events).publishEvent(new LessonPublished(7L));
    }

    @Test
    void doesNothingWhenTheLessonIsAlreadyPublished() {
        Lesson lesson = draft();
        lesson.publish();
        when(lessons.findById(7L)).thenReturn(Optional.of(lesson));

        service.publish(7L);

        verify(events, never()).publishEvent(new LessonPublished(7L));
    }

    @Test
    void failsWithoutNotFoundForAnUnknownLesson() {
        when(lessons.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.publish(99L)).isInstanceOf(LessonNotFoundException.class);
    }
}
