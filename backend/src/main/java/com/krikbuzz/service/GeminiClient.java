package com.krikbuzz.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Thin Gemini generateContent client. Key from GEMINI_API_KEY / app.gemini.api-key — never logged.
 */
@Service
public class GeminiClient {
  private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

  private final RestClient http;
  private final JsonMapper json;
  private final String apiKey;
  private final String model;

  public GeminiClient(
      RestClient.Builder builder,
      JsonMapper json,
      @Value("${app.gemini.api-key:}") String apiKey,
      @Value("${app.gemini.model:gemini-3.6-flash}") String model,
      @Value("${app.gemini.base-url:https://generativelanguage.googleapis.com/v1beta}") String baseUrl) {
    this.json = json;
    this.apiKey = apiKey == null ? "" : apiKey.trim();
    this.model = model == null || model.isBlank() ? "gemini-3.6-flash" : model.trim();
    this.http = builder.baseUrl(baseUrl).build();
  }

  public boolean isConfigured() {
    return !apiKey.isBlank();
  }

  public String model() {
    return model;
  }

  /** Returns model text, or empty if unset / blank / HTTP or parse failure. */
  public Optional<String> generate(String prompt) {
    if (!isConfigured()) {
      return Optional.empty();
    }
    if (prompt == null || prompt.isBlank()) {
      return Optional.empty();
    }
    try {
      Map<String, Object> body = Map.of(
          "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
          "generationConfig", Map.of("temperature", 0.2, "maxOutputTokens", 256));
      String raw = http.post()
          .uri("/models/{model}:generateContent", model)
          .contentType(MediaType.APPLICATION_JSON)
          .header("x-goog-api-key", apiKey)
          .body(body)
          .retrieve()
          .onStatus(status -> status.value() >= 400, (req, res) -> {
            String errBody = new String(res.getBody().readAllBytes());
            String snippet = errBody.length() > 200 ? errBody.substring(0, 200) : errBody;
            log.warn("Gemini HTTP {} for model {}: {}", res.getStatusCode().value(), model, snippet);
            throw new IllegalStateException("Gemini HTTP " + res.getStatusCode().value());
          })
          .body(String.class);
      String text = extractText(raw);
      if (text == null || text.isBlank()) {
        log.warn("Gemini returned empty text for model {}", model);
        return Optional.empty();
      }
      return Optional.of(text.trim());
    } catch (Exception e) {
      log.warn("Gemini generateContent failed for model {}: {}", model, e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
      return Optional.empty();
    }
  }

  private String extractText(String raw) {
    if (raw == null || raw.isBlank()) return null;
    JsonNode root = json.readTree(raw);
    JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
    if (!parts.isArray() || parts.isEmpty()) return null;
    StringBuilder sb = new StringBuilder();
    for (JsonNode part : parts) {
      String t = part.path("text").asString(null);
      if (t != null && !t.isBlank()) {
        if (sb.length() > 0) sb.append('\n');
        sb.append(t);
      }
    }
    return sb.length() == 0 ? null : sb.toString();
  }
}
