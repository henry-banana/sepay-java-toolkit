package com.github.henrybanana.sepay.core.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class SepayEventMapperTest {

    @Test
    void toNormalizedEvent_whenPayloadIsValid_thenMapsCanonicalFields() {
        SepayEventMapper mapper = new SepayEventMapper(Clock.fixed(
                Instant.parse("2026-06-27T10:00:00Z"),
                ZoneOffset.UTC));
        SepayWebhookPayload payload = new SepayWebhookPayload(
                92704L,
                "VCB",
                "2024-07-02 11:08:33",
                "1017588888",
                null,
                "TKB123456",
                "TKB123456 chuyen tien",
                "in",
                "desc",
                500000L,
                700000L,
                "FT123");

        SepayNormalizedEvent event = mapper.toNormalizedEvent(payload);

        assertThat(event.eventId()).isEqualTo("sepay_92704");
        assertThat(event.provider()).isEqualTo("SEPAY");
        assertThat(event.sepayTransactionId()).isEqualTo(92704L);
        assertThat(event.paymentCode()).isEqualTo("TKB123456");
        assertThat(event.amount()).isEqualTo(500000L);
        assertThat(event.currency()).isEqualTo("VND");
        assertThat(event.occurredAt()).isEqualTo("2024-07-02T04:08:33Z");
        assertThat(event.receivedAt()).isEqualTo("2026-06-27T10:00:00Z");
    }
}
