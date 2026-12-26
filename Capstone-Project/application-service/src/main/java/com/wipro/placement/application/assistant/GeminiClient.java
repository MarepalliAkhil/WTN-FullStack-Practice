package com.wipro.placement.application.assistant;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

// Optional: Google Gemini for questions the built-in assistant cannot answer from the placement data
// (for example "explain polymorphism" or "how do I answer 'tell me about yourself'?").
// Off unless GEMINI_API_KEY is set in wipro-local.properties (a free key from https://aistudio.google.com).
// The key is sent in a header, never in the URL, and never appears in the code or the logs.
// Only the student's own data and overall statistics are sent, never other students' details.
@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private final String apiKey;
    private final String model;
    private final RestClient rest;

    public GeminiClient(@Value("${app.ai.gemini-key:}") String apiKey,
                        @Value("${app.ai.model:gemini-flash-latest}") String model,
                        @Value("${app.ai.url:https://generativelanguage.googleapis.com/v1beta}") String url) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(8000);
        factory.setReadTimeout(25000);
        this.rest = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    public boolean enabled() {
        return !apiKey.isEmpty();
    }

    public String model() {
        return model;
    }

    // the answer, or empty when Gemini is off or not reachable (the built-in answer is used then)
    public Optional<String> ask(String systemPrompt, String question) {
        if (!enabled()) {
            return Optional.empty();
        }
        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", question)))),
                "generationConfig", Map.of("temperature", 0.4, "maxOutputTokens", 900));
        try {
            JsonNode response = rest.post().uri("/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            StringBuilder text = new StringBuilder();
            if (response != null) {
                for (JsonNode part : response.path("candidates").path(0).path("content").path("parts")) {
                    text.append(part.path("text").asText(""));
                }
            }
            return text.isEmpty() ? Optional.empty() : Optional.of(text.toString().trim());
        } catch (Exception e) {
            log.warn("Gemini did not answer ({}): {}", model, e.getMessage());
            return Optional.empty();
        }
    }
}
