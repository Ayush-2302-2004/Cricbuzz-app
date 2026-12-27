package com.krikbuzz;

import com.krikbuzz.service.GeminiClient;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GeminiClientTest {
  @Test void notConfiguredWithoutKey() {
    var client = new GeminiClient(RestClient.builder(), JsonMapper.shared(), "", "gemini-3.6-flash",
        "https://generativelanguage.googleapis.com/v1beta");
    assertFalse(client.isConfigured());
    assertTrue(client.generate("hi").isEmpty());
  }

  @Test void extractsTextAndSendsApiKeyHeader() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.6-flash:generateContent"))
        .andExpect(method(org.springframework.http.HttpMethod.POST))
        .andExpect(header("x-goog-api-key", "test-key"))
        .andRespond(withSuccess("""
            {"candidates":[{"content":{"parts":[{"text":"Hello fan"}]}}]}
            """, MediaType.APPLICATION_JSON));

    var client = new GeminiClient(builder, JsonMapper.shared(), "test-key", "gemini-3.6-flash",
        "https://generativelanguage.googleapis.com/v1beta");
    assertEquals("Hello fan", client.generate("ping").orElseThrow());
    server.verify();
  }

  @Test void emptyApiResponseYieldsEmpty() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(anything())
        .andRespond(withSuccess("{\"candidates\":[]}", MediaType.APPLICATION_JSON));

    var client = new GeminiClient(builder, JsonMapper.shared(), "test-key", "gemini-3.6-flash",
        "https://generativelanguage.googleapis.com/v1beta");
    assertTrue(client.generate("ping").isEmpty());
  }
}
