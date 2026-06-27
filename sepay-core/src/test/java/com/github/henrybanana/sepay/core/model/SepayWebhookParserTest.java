package com.github.henrybanana.sepay.core.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SepayWebhookParserTest {

    private final SepayWebhookParser parser = SepayWebhookParser.createDefault();

    @Test
    void parse_whenCodeIsNull_thenPreservesNullCode() {
        String rawBody = """
                {"id":92704,"gateway":"VCB","transactionDate":"2024-07-02 11:08:33","accountNumber":"1017588888","subAccount":null,"code":null,"content":"payment","transferType":"in","description":"desc","transferAmount":500000,"accumulated":700000,"referenceCode":"FT123"}
                """;

        SepayWebhookPayload payload = parser.parse(rawBody);

        assertThat(payload.id()).isEqualTo(92704L);
        assertThat(payload.code()).isNull();
    }

    @Test
    void parse_whenCodeIsEmptyString_thenPreservesEmptyCode() {
        String rawBody = """
                {"id":92704,"gateway":"VCB","transactionDate":"2024-07-02 11:08:33","accountNumber":"1017588888","subAccount":"","code":"","content":"payment","transferType":"in","description":"desc","transferAmount":500000,"accumulated":700000,"referenceCode":"FT123"}
                """;

        SepayWebhookPayload payload = parser.parse(rawBody);

        assertThat(payload.code()).isEmpty();
        assertThat(payload.subAccount()).isEmpty();
    }
}
