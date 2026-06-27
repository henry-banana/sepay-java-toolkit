package com.github.henrybanana.sepay.core.security;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;

class HmacSha256VerifierTest {

    private static final String RAW_BODY = "{\"id\":92704,\"code\":\"TKB123\"}";
    private static final String SIGNING_VALUE = HmacSha256VerifierTest.class.getName();
    private static final Instant NOW = Instant.parse("2026-06-27T10:00:00Z");
    private final HmacSha256Verifier verifier = new HmacSha256Verifier(300, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void verify_whenValidSignatureWithPrefix_thenReturnsTrue() {
        String timestamp = String.valueOf(NOW.getEpochSecond());
        String signature = "sha256=" + computeHmac(SIGNING_VALUE, timestamp + "." + RAW_BODY);

        boolean result = verifier.verify(RAW_BODY, signature, timestamp, SIGNING_VALUE);

        assertThat(result).isTrue();
    }

    @Test
    void verify_whenValidSignatureWithoutPrefix_thenReturnsTrue() {
        String timestamp = String.valueOf(NOW.getEpochSecond());
        String signature = computeHmac(SIGNING_VALUE, timestamp + "." + RAW_BODY);

        boolean result = verifier.verify(RAW_BODY, signature, timestamp, SIGNING_VALUE);

        assertThat(result).isTrue();
    }

    @Test
    void verify_whenWrongSecret_thenReturnsFalse() {
        String timestamp = String.valueOf(NOW.getEpochSecond());
        String signature = "sha256=" + computeHmac(SIGNING_VALUE, timestamp + "." + RAW_BODY);

        boolean result = verifier.verify(RAW_BODY, signature, timestamp, SIGNING_VALUE + ".wrong");

        assertThat(result).isFalse();
    }

    @Test
    void verify_whenModifiedBody_thenReturnsFalse() {
        String timestamp = String.valueOf(NOW.getEpochSecond());
        String signature = "sha256=" + computeHmac(SIGNING_VALUE, timestamp + "." + RAW_BODY);

        boolean result = verifier.verify(RAW_BODY + " ", signature, timestamp, SIGNING_VALUE);

        assertThat(result).isFalse();
    }

    @Test
    void verify_whenTimestampExpired_thenReturnsFalse() {
        String timestamp = String.valueOf(NOW.minusSeconds(301).getEpochSecond());
        String signature = "sha256=" + computeHmac(SIGNING_VALUE, timestamp + "." + RAW_BODY);

        boolean result = verifier.verify(RAW_BODY, signature, timestamp, SIGNING_VALUE);

        assertThat(result).isFalse();
    }

    @Test
    void verify_whenTimestampTooFarFuture_thenReturnsFalse() {
        String timestamp = String.valueOf(NOW.plusSeconds(301).getEpochSecond());
        String signature = "sha256=" + computeHmac(SIGNING_VALUE, timestamp + "." + RAW_BODY);

        boolean result = verifier.verify(RAW_BODY, signature, timestamp, SIGNING_VALUE);

        assertThat(result).isFalse();
    }

    @Test
    void verify_whenMissingSignatureHeader_thenReturnsFalse() {
        String timestamp = String.valueOf(NOW.getEpochSecond());

        boolean result = verifier.verify(RAW_BODY, null, timestamp, SIGNING_VALUE);

        assertThat(result).isFalse();
    }

    @Test
    void verify_whenMissingTimestampHeader_thenReturnsFalse() {
        boolean result = verifier.verify(RAW_BODY, "sha256=abc", null, SIGNING_VALUE);

        assertThat(result).isFalse();
    }

    @Test
    void verify_whenMalformedTimestampHeader_thenReturnsFalse() {
        boolean result = verifier.verify(RAW_BODY, "sha256=abc", "not-a-timestamp", SIGNING_VALUE);

        assertThat(result).isFalse();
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
