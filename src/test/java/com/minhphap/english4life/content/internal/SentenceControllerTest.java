package com.minhphap.english4life.content.internal;

import com.minhphap.english4life.content.LessonNotFoundException;
import com.minhphap.english4life.content.SentenceCatalog;
import com.minhphap.english4life.content.SentenceSummary;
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

@WebMvcTest(SentenceController.class)
@Import(SecurityConfig.class)
public class SentenceControllerTest {
    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    SentenceCatalog catalog;

    @Test
    void exposesOnlyIdPositionAndMeaning() {
        when(catalog.findByPublishedLesson(1L))
                .thenReturn(List.of(new SentenceSummary(10L, 2, "Xin chao")));

        assertThat(mvc.get().uri("/api/lessons/1/sentences"))
                .hasStatusOk()
                .bodyJson()
                .isStrictlyEqualTo("[{\"id\":10,\"position\":2,\"meaningVi\":\"Xin chao\"}]");
    }

    @Test
    void returns404ProblemDetailWhenLessonDoesNotExist() {
        when(catalog.findByPublishedLesson(99L))
                .thenThrow(new LessonNotFoundException(99L));
        assertThat(mvc.get().uri("/api/lessons/99/sentences"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Lesson not found");
    }


}
