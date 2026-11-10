package com.estateconnect.app.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Minimal client for Google's Gemini text-generation API.
 *
 * <p>Responsibilities: send a prompt and return the generated text. It is
 * "disabled" when no API key is configured. It never throws and never returns
 * null: every problem (no key, network error, non-200 status, unexpected
 * response) is logged and returned as an empty {@link Optional}, so callers
 * can fall back to another strategy.</p>
 */
@Service
public class GeminiService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GeminiService.class);

    private static final int CONNECT_TIMEOUT_SECONDS = 10;
    private static final int REQUEST_TIMEOUT_SECONDS = 15;
    private static final int HTTP_OK = 200;

    private static final String API_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String GENERATE_ACTION = ":generateContent";
    private static final String API_KEY_HEADER = "x-goog-api-key";
    private static final String CONTENT_TYPE_HEADER = "Content-Type";
    private static final String JSON_CONTENT_TYPE = "application/json";
    private static final String RESPONSE_TEXT_PATH = "/candidates/0/content/parts/0/text";

    private final String apiKey;
    private final String generationModel;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    /**
     * @param apiKey          Gemini API key; empty disables the service
     * @param generationModel model name, e.g. gemini-2.5-flash
     * @param objectMapper    Spring's shared JSON mapper
     */
    public GeminiService(@Value("${gemini.api.key:}") String apiKey,
                         @Value("${gemini.generation.model:gemini-2.5-flash}") String generationModel,
                         ObjectMapper objectMapper) {
        this.apiKey = apiKey;
        this.generationModel = generationModel;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(CONNECT_TIMEOUT_SECONDS))
                .build();
    }

    /**
     * @return true when an API key is configured
     */
    public boolean isEnabled() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * Sends a prompt to Gemini and returns the generated text.
     *
     * @param prompt the prompt text
     * @return the generated text, or an empty Optional if the service is
     *         disabled or the call fails for any reason
     */
    public Optional<String> generate(String prompt) {
        if (!isEnabled()) {
            return Optional.empty();
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_BASE_URL + generationModel + GENERATE_ACTION))
                    // Key goes in a header, not the URL, so it never appears in logs.
                    .header(API_KEY_HEADER, apiKey)
                    .header(CONTENT_TYPE_HEADER, JSON_CONTENT_TYPE)
                    .POST(HttpRequest.BodyPublishers.ofString(buildRequestBody(prompt)))
                    .timeout(Duration.ofSeconds(REQUEST_TIMEOUT_SECONDS))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != HTTP_OK) {
                LOGGER.warn("Gemini API returned status code: {}", response.statusCode());
                return Optional.empty();
            }

            JsonNode textNode = objectMapper.readTree(response.body()).at(RESPONSE_TEXT_PATH);
            if (textNode.isMissingNode()) {
                LOGGER.warn("Gemini API response did not contain generated text");
                return Optional.empty();
            }
            return Optional.of(textNode.asText());

        } catch (IOException exception) {
            LOGGER.error("Error while calling Gemini API", exception);
            return Optional.empty();
        } catch (InterruptedException exception) {
            // Restore the interrupt flag so the calling thread can still see it.
            Thread.currentThread().interrupt();
            LOGGER.warn("Gemini API call was interrupted");
            return Optional.empty();
        }
    }

    /**
     * Builds {"contents":[{"parts":[{"text": prompt}]}]} with Jackson, which
     * escapes the prompt safely.
     */
    private String buildRequestBody(String prompt) throws IOException {
        ObjectNode body = objectMapper.createObjectNode();
        body.putArray("contents").addObject().putArray("parts").addObject().put("text", prompt);
        return objectMapper.writeValueAsString(body);
    }
}
