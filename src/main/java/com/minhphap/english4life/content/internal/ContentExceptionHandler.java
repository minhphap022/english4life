package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.LessonNotFoundException;
import com.minhphap.english4life.content.TopicNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ContentExceptionHandler {

    @ExceptionHandler(TopicNotFoundException.class)
    ProblemDetail handleTopicNotFound(TopicNotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setTitle("Topic not found");
        return problem;
    }

    @ExceptionHandler(LessonNotFoundException.class)
    ProblemDetail handleLessonNotFound(LessonNotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setTitle("Lesson not found");
        return problem;
    }
}