package com.github.henrybanana.sepay.example;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "sepay.webhook.timestamp-tolerance-seconds=300")
@AutoConfigureMockMvc
class SampleConsumerE2ETest {

    private static final String SIGNING_VALUE = SampleConsumerE2ETest.class.getName();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InMemoryPaymentEventStore eventStore;

    @DynamicPropertySource
    static void sepayProperties(DynamicPropertyRegistry registry) {
        registry.add("sepay.webhook.secret", () -> SIGNING_VALUE);
    }

    @BeforeEach
    void setUp() {
        eventStore.clear();
    }

    @Test
    void receiveWebhook_whenSignatureIsValid_thenReturnsSuccessAndDispatchesEvent() throws Exception {
        String rawBody = samplePayload("in");
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String signature = "sha256=" + computeHmac(SIGNING_VALUE, timestamp + "." + rawBody);

        mockMvc.perform(post("/webhooks/sepay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-SePay-Timestamp", timestamp)
                        .header("X-SePay-Signature", signature)
                        .content(rawBody))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"success\":true}"));

        assertThat(eventStore.events()).hasSize(1);
        assertThat(eventStore.events().getFirst().paymentCode()).isEqualTo("TKB123456");
    }

    @Test
    void receiveWebhook_whenSignatureIsInvalid_thenReturnsUnauthorizedAndDoesNotDispatch() throws Exception {
        String rawBody = samplePayload("in");
        String timestamp = String.valueOf(Instant.now().getEpochSecond());

        mockMvc.perform(post("/webhooks/sepay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-SePay-Timestamp", timestamp)
                        .header("X-SePay-Signature", "sha256=bad")
                        .content(rawBody))
                .andExpect(status().isUnauthorized());

        assertThat(eventStore.events()).isEmpty();
    }

    private static String samplePayload(String transferType) {
        return """
                {"id":92704,"gateway":"VCB","transactionDate":"2024-07-02 11:08:33","accountNumber":"1017588888","subAccount":null,"code":"TKB123456","content":"TKB123456 chuyen tien","transferType":"%s","description":"desc","transferAmount":500000,"accumulated":700000,"referenceCode":"FT123"}
                """.formatted(transferType).trim();
    }

    private static String computeHmac(String signingValue, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signingValue.getBytes(UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
