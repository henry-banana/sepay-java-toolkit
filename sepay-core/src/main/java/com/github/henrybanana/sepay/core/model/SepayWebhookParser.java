package com.github.henrybanana.sepay.core.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.henrybanana.sepay.core.exception.SepayPayloadException;

/**
 * Parses raw SePay webhook JSON into SDK payload records.
 */
public final class SepayWebhookParser {

    private final ObjectMapper objectMapper;

    /**
     * Creates a parser with a caller-supplied object mapper.
     *
     * @param objectMapper mapper used for payload parsing
     */
    public SepayWebhookParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Creates the default parser used by the SDK.
     *
     * @return parser with unknown-field tolerant Jackson configuration
     */
    public static SepayWebhookParser createDefault() {
        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return new SepayWebhookParser(mapper);
    }

    /**
     * Parses a raw request body. The caller must verify signatures before passing
     * parsed data to business code.
     *
     * @param rawBody raw HTTP request body
     * @return parsed SePay payload
     */
    public SepayWebhookPayload parse(String rawBody) {
        if (rawBody == null || rawBody.isBlank()) {
            throw new SepayPayloadException("SePay webhook payload is empty");
        }
        try {
            return objectMapper.readValue(rawBody, SepayWebhookPayload.class);
        } catch (JsonProcessingException e) {
            throw new SepayPayloadException("SePay webhook payload is invalid JSON", e);
        }
    }
}
