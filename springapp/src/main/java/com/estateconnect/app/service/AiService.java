package com.estateconnect.app.service;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.StreamSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.estateconnect.app.model.FeedbackAnalysis;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Sentiment analysis for user feedback.
 *
 * <p>Responsibilities: ask Gemini (through {@link GeminiService}) for the
 * sentiment, a score between 0 and 1, and up to three theme tags. If Gemini is
 * not configured, fails, or returns something unreadable, a simple keyword
 * check is used instead, so feedback is never left without an analysis.
 * Called by {@code FeedbackServiceImpl} when a new feedback is saved.</p>
 */
@Service
public class AiService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiService.class);

    private static final String POSITIVE = "Positive";
    private static final String NEGATIVE = "Negative";
    private static final String NEUTRAL = "Neutral";
    private static final String DEFAULT_TAG = "service";

    /** Score used when the sentiment is unknown or neutral. */
    private static final double NEUTRAL_SCORE = 0.5;
    /** Score given by the keyword fallback to clearly positive feedback. */
    private static final double POSITIVE_SCORE = 0.92;
    /** Score given by the keyword fallback to clearly negative feedback. */
    private static final double NEGATIVE_SCORE = 0.18;

    /** Markdown fences Gemini sometimes wraps its JSON in. */
    private static final String JSON_CODE_FENCE = "```json";
    private static final String CODE_FENCE = "```";

    private static final String FIELD_SENTIMENT = "sentiment";
    private static final String FIELD_SCORE = "sentimentScore";
    private static final String FIELD_TAGS = "tags";

    /** Prompt sent to Gemini; %s is replaced by the feedback text. */
    private static final String PROMPT_TEMPLATE = """
            Analyze the sentiment of this real estate customer feedback and extract 1 to 3 relevant \
            lowercase theme tags (such as pricing, location, property condition, agent responsiveness, \
            communication, service quality).
            Feedback: "%s"
            Return ONLY a valid JSON object in this exact format with no extra markdown or code fences:
            {"sentiment": "Positive"|"Neutral"|"Negative", "sentimentScore": 0.0-1.0, "tags": ["tag1", "tag2"]}
            """;

    private static final List<String> POSITIVE_WORDS = List.of(
            "excellent", "great", "good", "satisfied", "smooth", "loved", "best", "amazing", "liked");

    private static final List<String> NEGATIVE_WORDS = List.of(
            "bad", "poor", "terrible", "not satisfactory", "disappointed", "issue", "worst", "hate");

    /** One theme tag and the words that trigger it in the keyword fallback. */
    private record TagRule(String tag, List<String> keywords) { }

    private static final List<TagRule> TAG_RULES = List.of(
            new TagRule("pricing", List.of("price", "pricing", "cost", "expensive", "rate")),
            new TagRule("location", List.of("location", "area", "city", "place")),
            new TagRule("service quality", List.of("service", "staff", "support", "help", "team")),
            new TagRule("property condition", List.of("condition", "room", "clean", "villa", "flat", "amenities")),
            new TagRule("agent responsiveness", List.of("agent", "response", "quick", "fast")),
            new TagRule("communication", List.of("communication", "call", "chat")));

    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    /**
     * @param geminiService client for the Gemini API
     * @param objectMapper  Spring's shared JSON mapper
     */
    public AiService(GeminiService geminiService, ObjectMapper objectMapper) {
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    /**
     * Analyses one feedback text. Never returns null.
     *
     * @param feedbackText the text to analyse; may be null or blank
     * @return the sentiment, a score between 0 and 1, and tags (never null)
     */
    public FeedbackAnalysis analyzeFeedback(String feedbackText) {
        if (isNullOrBlank(feedbackText)) {
            return new FeedbackAnalysis(NEUTRAL, NEUTRAL_SCORE, List.of());
        }

        if (!geminiService.isEnabled()) {
            return keywordFallback(feedbackText);
        }

        Optional<String> rawResponse = geminiService.generate(PROMPT_TEMPLATE.formatted(feedbackText));
        if (rawResponse.isEmpty()) {
            return keywordFallback(feedbackText);
        }

        try {
            return parseGeminiResponse(rawResponse.get());
        } catch (IOException exception) {
            // Gemini answered, but not with the JSON we asked for.
            LOGGER.warn("Could not parse Gemini response, using keyword fallback: {}", exception.getMessage());
            return keywordFallback(feedbackText);
        }
    }

    /**
     * Reads Gemini's JSON answer. Missing fields fall back to neutral values.
     */
    private FeedbackAnalysis parseGeminiResponse(String rawResponse) throws IOException {
        JsonNode rootNode = objectMapper.readTree(cleanGeminiResponse(rawResponse));

        String sentiment = rootNode.path(FIELD_SENTIMENT).asText(NEUTRAL);
        double sentimentScore = rootNode.path(FIELD_SCORE).asDouble(NEUTRAL_SCORE);

        JsonNode tagsNode = rootNode.path(FIELD_TAGS);
        List<String> tags = tagsNode.isArray()
                ? StreamSupport.stream(tagsNode.spliterator(), false)
                        .map(tag -> tag.asText().toLowerCase(Locale.ROOT).trim())
                        .filter(tag -> !tag.isBlank())
                        .toList()
                : List.of();

        return new FeedbackAnalysis(sentiment, sentimentScore, tags);
    }

    /**
     * Removes the markdown code fences Gemini sometimes adds around the JSON.
     *
     * @param response raw Gemini text; null is treated as empty
     */
    private String cleanGeminiResponse(String response) {
        if (response == null) {
            return "";
        }

        String cleaned = response.trim();

        if (cleaned.startsWith(JSON_CODE_FENCE)) {
            cleaned = cleaned.substring(JSON_CODE_FENCE.length());
        } else if (cleaned.startsWith(CODE_FENCE)) {
            cleaned = cleaned.substring(CODE_FENCE.length());
        }

        if (cleaned.endsWith(CODE_FENCE)) {
            cleaned = cleaned.substring(0, cleaned.length() - CODE_FENCE.length());
        }

        return cleaned.trim();
    }

    /**
     * Keyword-based analysis used when Gemini is unavailable.
     */
    private FeedbackAnalysis keywordFallback(String feedbackText) {
        String text = feedbackText.toLowerCase(Locale.ROOT);
        List<String> tags = extractTags(text);

        if (containsAny(text, POSITIVE_WORDS)) {
            return new FeedbackAnalysis(POSITIVE, POSITIVE_SCORE, tags);
        }
        if (containsAny(text, NEGATIVE_WORDS)) {
            return new FeedbackAnalysis(NEGATIVE, NEGATIVE_SCORE, tags);
        }
        return new FeedbackAnalysis(NEUTRAL, NEUTRAL_SCORE, tags);
    }

    /**
     * Finds theme tags by keyword. Never returns null or an empty list.
     *
     * @param text lowercase feedback text
     */
    private List<String> extractTags(String text) {
        List<String> tags = TAG_RULES.stream()
                .filter(rule -> containsAny(text, rule.keywords()))
                .map(TagRule::tag)
                .toList();

        return tags.isEmpty() ? List.of(DEFAULT_TAG) : tags;
    }

    /**
     * @param text     lower-case feedback text
     * @param keywords words to look for
     * @return true when the text contains at least one of the words
     */
    private static boolean containsAny(String text, List<String> keywords) {
        return keywords.stream().anyMatch(text::contains);
    }

    /**
     * @param value text to check
     * @return true when the text is null, empty or only spaces
     */
    private static boolean isNullOrBlank(String value) {
        return value == null || value.isBlank();
    }
}
