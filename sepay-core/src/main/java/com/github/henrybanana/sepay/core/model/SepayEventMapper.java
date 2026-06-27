package com.github.henrybanana.sepay.core.model;

import com.github.henrybanana.sepay.core.exception.SepayPayloadException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Maps SePay provider payloads into normalized SDK events.
 */
public final class SepayEventMapper {

    private static final String PROVIDER = "SEPAY";
    private static final String CURRENCY = "VND";
    private static final ZoneId SEPAY_DEFAULT_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter SEPAY_LOCAL_DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Clock clock;

    /**
     * Creates a mapper using the system clock.
     */
    public SepayEventMapper() {
        this(Clock.systemUTC());
    }

    /**
     * Creates a mapper using a caller-supplied clock.
     *
     * @param clock clock used for {@code receivedAt}
     */
    public SepayEventMapper(Clock clock) {
        this.clock = clock;
    }

    /**
     * Converts a raw SePay payload into a normalized event.
     *
     * @param payload parsed SePay payload
     * @return normalized event for consumer business code
     */
    public SepayNormalizedEvent toNormalizedEvent(SepayWebhookPayload payload) {
        if (payload == null) {
            throw new SepayPayloadException("SePay webhook payload is required");
        }
        if (payload.id() == null) {
            throw new SepayPayloadException("SePay webhook payload id is required");
        }
        return new SepayNormalizedEvent(
                payload.toEventId(),
                PROVIDER,
                payload.id(),
                payload.gateway(),
                payload.accountNumber(),
                payload.code(),
                payload.transferType(),
                payload.transferAmount(),
                CURRENCY,
                payload.referenceCode(),
                payload.content(),
                parseOccurredAt(payload.transactionDate()),
                clock.instant());
    }

    private static Instant parseOccurredAt(String transactionDate) {
        if (transactionDate == null || transactionDate.isBlank()) {
            throw new SepayPayloadException("SePay webhook transactionDate is required");
        }
        try {
            return Instant.parse(transactionDate);
        } catch (DateTimeParseException ignored) {
            // SePay examples use local Vietnam time: yyyy-MM-dd HH:mm:ss.
        }
        try {
            return LocalDateTime.parse(transactionDate, SEPAY_LOCAL_DATE_TIME)
                    .atZone(SEPAY_DEFAULT_ZONE)
                    .toInstant();
        } catch (DateTimeParseException e) {
            throw new SepayPayloadException("SePay webhook transactionDate is invalid", e);
        }
    }
}
