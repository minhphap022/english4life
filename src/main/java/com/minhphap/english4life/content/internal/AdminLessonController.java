package com.minhphap.english4life.content.internal;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/lessons")
class AdminLessonController {
    private final LessonPublishingService publishing;

    AdminLessonController(LessonPublishingService publishing) {
        this.publishing = publishing;
    }

    @PostMapping("/{lessonId}/publish")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void publish(@PathVariable Long lessonId) {
        publishing.publish(lessonId);
    }
}
