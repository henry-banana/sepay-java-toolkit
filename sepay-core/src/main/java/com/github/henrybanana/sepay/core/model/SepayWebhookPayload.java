package com.github.henrybanana.sepay.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Raw SePay webhook payload model.
 *
 * @param id stable SePay transaction identifier
 * @param gateway bank gateway name
 * @param transactionDate transaction date string supplied by SePay
 * @param accountNumber receiving account number
 * @param subAccount optional virtual account or sub-account value
 * @param code payment code extracted by SePay
 * @param content bank transfer content
 * @param transferType SePay transfer type, normally {@code in} or {@code out}
 * @param description transaction description
 * @param transferAmount transferred amount in VND
 * @param accumulated accumulated account balance reported by SePay
 * @param referenceCode bank reference code
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SepayWebhookPayload(
        Long id,
        String gateway,
        String transactionDate,
        String accountNumber,
        String subAccount,
        String code,
        String content,
        String transferType,
        String description,
        Long transferAmount,
        Long accumulated,
        String referenceCode) {

    /**
     * Creates the canonical SDK event id for this SePay transaction.
     *
     * @return event id using the {@code sepay_} prefix
     */
    public String toEventId() {
        return "sepay_" + id;
    }
}
