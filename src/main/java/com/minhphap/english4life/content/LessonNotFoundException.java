package com.minhphap.english4life.content;

public class LessonNotFoundException extends RuntimeException {
    public LessonNotFoundException(Long lessonId) {
        super("Lesson " + lessonId + " not found");
    }
}
