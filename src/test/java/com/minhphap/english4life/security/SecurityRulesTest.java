package com.minhphap.english4life.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest(SecurityRulesTest.ProbeController.class)
@Import({SecurityConfig.class, SecurityRulesTest.ProbeController.class})
public class SecurityRulesTest {
    @Autowired
    MockMvcTester mvc;

    @RestController
    static class ProbeController {
        @GetMapping({
                "/api/topics", "/api/topics/{id}/lessons",
                "/api/lessons/{id}/sentences", "/api/lessons/{id}/progress",
                "/api/sentences/{id}/audio",
                "/api/admin/ping", "/api/other", "/actuator/health"})
        String get() {
            return "ok";
        }

        @PostMapping({"/api/auth/register", "/api/topics", "/api/admin/lessons/{id}/publish"})
        String post() {
            return "ok";
        }
    }

    @Test
    void catalogReadsArePublic() {
        assertThat(mvc.get().uri("/api/topics")).hasStatusOk();
        assertThat(mvc.get().uri("/api/topics/1/lessons")).hasStatusOk();
        assertThat(mvc.get().uri("/api/lessons/1/sentences")).hasStatusOk();
    }

    @Test
    void audioReadsArePublic() {
        assertThat(mvc.get().uri("/api/sentences/1/audio")).hasStatusOk();
    }

    @Test
    void authPathsArePublic() {
        assertThat(mvc.post().uri("/api/auth/register")).hasStatusOk();
    }

    @Test
    void healthIsPublic() {
        assertThat(mvc.get().uri("/actuator/health")).hasStatusOk();
    }

    @Test
    void adminPathsReturn401WithoutLogin() {
        assertThat(mvc.get().uri("/api/admin/ping")).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(mvc.post().uri("/api/admin/lessons/1/publish")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void perUserPathsRequireLogin() {
        assertThat(mvc.get().uri("/api/lessons/1/progress")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void postToCatalogRequiresLogin() {
        assertThat(mvc.post().uri("/api/topics")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void unknownPathsRequireLogin() {
        assertThat(mvc.get().uri("/api/other")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @WithMockUser
    void loggedInUserCanReachOtherPaths() {
        assertThat(mvc.get().uri("/api/other")).hasStatusOk();
    }
}
