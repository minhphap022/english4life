package com.minhphap.english4life.audio.internal;

import com.minhphap.english4life.audio.AudioGenerationException;
import com.minhphap.english4life.audio.AudioGenerator;
import com.minhphap.english4life.audio.AudioSpeed;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.HtmlUtils;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;

@Component
class AzureSpeechAudioGenerator implements AudioGenerator {
    private static final String OUTPUT_FORMAT = "audio-24khz-48kbitrate-mono-mp3";
    private static final MediaType SSML = MediaType.parseMediaType("application/ssml+xml");

    private final AzureSpeechProperties props;
    private final RestClient client;

    AzureSpeechAudioGenerator(AzureSpeechProperties props) {
        this.props = props;
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(props.connectTimeout())
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(props.readTimeout());
        this.client = RestClient.builder()
                .baseUrl("https://" + props.region() + ".tts.speech.microsoft.com")
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public byte[] generate(String text, AudioSpeed speed) {
        if (props.key() == null || props.key().isBlank()) {
            throw new AudioGenerationException("AZURE_SPEECH_KEY is not set");
        }
        byte[] ssml = buildSsml(text, speed).getBytes(StandardCharsets.UTF_8);
        try {
            byte[] audio = client.post()
                    .uri("/cognitiveservices/v1")
                    .header("Ocp-Apim-Subscription-Key", props.key())
                    .header("X-Microsoft-OutputFormat", OUTPUT_FORMAT)
                    .header("User-Agent", "english4life")
                    .contentType(SSML)
                    .body(ssml)
                    .retrieve()
                    .body(byte[].class);
            if (audio == null || audio.length == 0) {
                throw new AudioGenerationException("Azure returned an empty audio body");
            }
            return audio;
        } catch (RestClientResponseException e) {
            throw new AudioGenerationException(
                    "Azure TTS failed with HTTP " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new AudioGenerationException("Azure TTS call failed", e);
        }
    }

    @Override
    public String voiceName() {
        return props.voice();
    }

    private String buildSsml(String text, AudioSpeed speed) {
        String safeText = HtmlUtils.htmlEscape(text);
        String spoken = speed == AudioSpeed.SLOW
                ? "<prosody rate=\"" + props.slowRate() + "\">" + safeText + "</prosody>"
                : safeText;
        return "<speak version='1.0' xml:lang='en-US'><voice name='" + props.voice() + "'>"
                + spoken + "</voice></speak>";
    }
}