package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.SentenceCatalog;
import com.minhphap.english4life.content.SentenceSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/lessons/{lessonId}/sentences")
class SentenceController {
    private final SentenceCatalog catalog;

    SentenceController(SentenceCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    List<SentenceSummary> list(@PathVariable Long lessonId) {
        return catalog.findByPublishedLesson(lessonId);
    }
}
