package com.smartfarmer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class GeminiService {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-1.5-flash}")
    private String model;

    public String generateText(String prompt) {
        return generateTextWithOptionalImage(prompt, null, null);
    }

    public String generateTextWithOptionalImage(String prompt, String photoBase64, String photoMimeType) {
        if (apiKey == null || apiKey.isBlank() || "dummy-key".equalsIgnoreCase(apiKey)) {
            return null;
        }
        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey;
            var content = objectMapper.createObjectNode();
            var parts = content.putArray("parts");
            parts.addObject().put("text", prompt);

            if (photoBase64 != null && !photoBase64.isBlank()) {
                String mime = (photoMimeType == null || photoMimeType.isBlank()) ? "image/jpeg" : photoMimeType.trim();
                parts.addObject()
                        .putObject("inlineData")
                        .put("mimeType", mime)
                        .put("data", photoBase64.trim());
            }

            String body = objectMapper.createObjectNode()
                    .putArray("contents")
                    .add(content)
                    .toString();

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) return null;

            JsonNode root = objectMapper.readTree(resp.body());
            JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            if (textNode.isMissingNode() || textNode.isNull()) return null;
            String text = textNode.asText();
            return text == null || text.isBlank() ? null : text.trim();
        } catch (Exception e) {
            return null;
        }
    }
}

