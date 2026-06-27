package com.github.henrybanana.sepay.spring.autoconfigure;

import com.github.henrybanana.sepay.core.model.SepayEventMapper;
import com.github.henrybanana.sepay.core.model.SepayNormalizedEvent;
import com.github.henrybanana.sepay.core.model.SepayWebhookParser;
import com.github.henrybanana.sepay.core.model.SepayWebhookPayload;
import com.github.henrybanana.sepay.core.security.SepaySignatureVerifier;
import java.util.List;
import org.springframework.http.HttpHeaders;

/**
 * Spring service that verifies, parses, maps, and dispatches SePay webhooks.
 */
public class SepayWebhookService {

    /**
     * Header name for SePay HMAC signatures.
     */
    public static final String SEPAY_SIGNATURE_HEADER = "X-SePay-Signature";

    /**
     * Header name for SePay request timestamps.
     */
    public static final String SEPAY_TIMESTAMP_HEADER = "X-SePay-Timestamp";

    private final SepayWebhookProperties properties;
    private final SepaySignatureVerifier verifier;
    private final SepayWebhookParser parser;
    private final SepayEventMapper mapper;
    private final List<SepayWebhookHandler> handlers;

    /**
     * Creates a service with SDK collaborators.
     *
     * @param properties webhook properties
     * @param verifier selected signature verifier
     * @param parser payload parser
     * @param mapper event mapper
     * @param handlers consumer handlers, may be empty
     */
    public SepayWebhookService(
            SepayWebhookProperties properties,
            SepaySignatureVerifier verifier,
            SepayWebhookParser parser,
            SepayEventMapper mapper,
            List<SepayWebhookHandler> handlers) {
        this.properties = properties;
        this.verifier = verifier;
        this.parser = parser;
        this.mapper = mapper;
        this.handlers = List.copyOf(handlers);
    }

    /**
     * Verifies and handles a SePay webhook request.
     *
     * @param rawBody raw HTTP request body
     * @param headers HTTP request headers
     * @return normalized event dispatched to handlers
     */
    public SepayNormalizedEvent verifyAndHandle(String rawBody, HttpHeaders headers) {
        if (!verify(rawBody, headers)) {
            throw new SepayWebhookAuthenticationException("SePay webhook authentication failed");
        }

        SepayWebhookPayload payload = parser.parse(rawBody);
        SepayNormalizedEvent event = mapper.toNormalizedEvent(payload);
        for (SepayWebhookHandler handler : handlers) {
            handler.handle(event);
        }
        return event;
    }

    private boolean verify(String rawBody, HttpHeaders headers) {
        if (headers == null) {
            return false;
        }
        return switch (properties.getAuthMode()) {
            case HMAC_SHA256 -> verifier.verify(
                    rawBody,
                    headers.getFirst(SEPAY_SIGNATURE_HEADER),
                    headers.getFirst(SEPAY_TIMESTAMP_HEADER),
                    properties.getSecret());
            case API_KEY -> verifier.verify(
                    rawBody,
                    headers.getFirst(HttpHeaders.AUTHORIZATION),
                    null,
                    properties.getApiKey());
            case NONE -> verifier.verify(rawBody, null, null, null);
        };
    }
}
