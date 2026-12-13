package com.edumatrix.backend.ai;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

// Sends a prompt to the Google Gemini AI and returns its answer.
// The API key comes from AI_API_KEY in secrets.properties.
@Component
public class GeminiClient {

    private final RestClient restClient = RestClient.create();
    private final String apiKey;
    private final String model;

    // ":" after the name means "use this default if the value is missing"
    public GeminiClient(@Value("${AI_API_KEY:}") String apiKey,
                        @Value("${AI_MODEL:gemini-2.5-flash}") String model) {
        this.apiKey = apiKey;
        this.model = model;
    }

    // True if an API key was given
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    // Send the prompt and return the AI's text answer
    @SuppressWarnings({"unchecked", "rawtypes"})
    public String generate(String prompt) {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent";

        // Request body: {"contents":[{"parts":[{"text": prompt}]}]}
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));

        Map response = restClient.post()
                .uri(url)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        // Answer is at: candidates[0].content.parts[0].text
        List candidates = (List) response.get("candidates");
        Map firstCandidate = (Map) candidates.get(0);
        Map content = (Map) firstCandidate.get("content");
        List parts = (List) content.get("parts");
        Map firstPart = (Map) parts.get(0);
        return (String) firstPart.get("text");
    }
}
