package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.LessonCatalog;
import com.minhphap.english4life.content.LessonSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/topics/{topicId}/lessons")
class LessonController {
    private final LessonCatalog catalog;

    LessonController(LessonCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    List<LessonSummary> list(@PathVariable Long topicId) {
        return catalog.findPublishedByTopic(topicId);
    }
}
