package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioSpeed;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class AudioAssetRepositoryTest {
    private static final String VOICE = "en-US-EmmaNeural";

    @Autowired
    AudioAssetRepository assets;

    @Autowired
    EntityManager em;

    @Test
    void findAnAssetByItsNaturalKey() {
        long sentenceId = insertSentence();
        assets.saveAndFlush(new AudioAsset(sentenceId, AudioSpeed.NORMAL, VOICE, "a/normal.mp3", 22));

        assertThat(assets.findBySentenceIdAndSpeedAndVoiceName(sentenceId, AudioSpeed.NORMAL, VOICE))
                .isPresent();
        assertThat(assets.findBySentenceIdAndSpeedAndVoiceName(sentenceId, AudioSpeed.SLOW, VOICE))
                .isEmpty();
    }

    @Test
    void rejectsTheSameSentenceSpeedVoiceTwice() {
        long sentenceId = insertSentence();
        assets.saveAndFlush(new AudioAsset(sentenceId, AudioSpeed.NORMAL, VOICE, "a/normal.mp3", 22));

        assertThatThrownBy(() ->
                assets.saveAndFlush(new AudioAsset(sentenceId, AudioSpeed.NORMAL, VOICE, "b/normal,mp3", 22)))
                        .isInstanceOf(DataIntegrityViolationException.class);
    }

    private long insertSentence() {
        em.createNativeQuery(
                        "insert into topics (level, slug, title) values ('A1', 'audio-test', 'Audio test')")
                .executeUpdate();
        em.createNativeQuery(
                        "insert into lessons (topic_id, title) "
                                + "select id, 'audio-test-lesson' from topics where slug = 'audio-test'")
                .executeUpdate();
        em.createNativeQuery(
                        "insert into sentences (lesson_id, position, text_en) "
                                + "select id, 1, 'Hello' from lessons where title = 'audio-test-lesson'")
                .executeUpdate();
        return ((Number) em.createNativeQuery(
                        "select s.id from sentences s join lessons l on l.id = s.lesson_id "
                                + "where l.title = 'audio-test-lesson'")
                .getSingleResult()).longValue();
    }
}
