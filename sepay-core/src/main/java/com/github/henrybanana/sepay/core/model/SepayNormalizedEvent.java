package com.github.henrybanana.sepay.core.model;

import java.time.Instant;

/**
 * Normalized payment event passed from the SDK to consumer business code.
 *
 * @param eventId canonical SDK event id, for example {@code sepay_92704}
 * @param provider provider name, always {@code SEPAY} in v0.1
 * @param sepayTransactionId stable SePay transaction identifier
 * @param gateway bank gateway name
 * @param accountNumber receiving account number
 * @param paymentCode payment code from the SePay {@code code} field
 * @param transferType raw SePay transfer type value
 * @param amount transferred amount in VND
 * @param currency currency code, always {@code VND} in v0.1
 * @param referenceCode bank reference code
 * @param content bank transfer content
 * @param occurredAt transaction occurrence time
 * @param receivedAt time the SDK normalized the event
 */
public record SepayNormalizedEvent(
        String eventId,
        String provider,
        Long sepayTransactionId,
        String gateway,
        String accountNumber,
        String paymentCode,
        String transferType,
        Long amount,
        String currency,
        String referenceCode,
        String content,
        Instant occurredAt,
        Instant receivedAt) {
}
