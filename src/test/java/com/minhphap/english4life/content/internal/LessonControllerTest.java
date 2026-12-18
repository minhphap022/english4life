package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.LessonCatalog;
import com.minhphap.english4life.content.LessonSummary;
import com.minhphap.english4life.content.TopicNotFoundException;
import com.minhphap.english4life.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@WebMvcTest(LessonController.class)
@Import(SecurityConfig.class)
public class LessonControllerTest {
    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    LessonCatalog catalog;

    @Test
    void returnsLessonAsJson() {
        when(catalog.findPublishedByTopic(1L))
                .thenReturn(List.of(new LessonSummary(10L, "At a cafe", 1)));

        assertThat(mvc.get().uri("/api/topics/1/lessons"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$[0].title").isEqualTo("At a cafe");
    }

    @Test
    void returns404ProblemDetailWhenTopicDoesNotExist() {
        when(catalog.findPublishedByTopic(99L)).thenThrow(new TopicNotFoundException(99L));

        assertThat(mvc.get().uri("/api/topics/99/lessons"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Topic not found");
    }

    @Test
    void returns400WhenTopicIdIsNotANumber() {
        assertThat(mvc.get().uri("/api/topics/abc/lessons"))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }
}
