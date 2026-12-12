package com.minhphap.english4life.content;

import java.util.List;

public interface SentenceTexts {
    List<SentenceText> findByLesson(Long lessonId);
}
