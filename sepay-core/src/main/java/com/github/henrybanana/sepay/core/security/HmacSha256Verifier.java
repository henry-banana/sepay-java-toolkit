package com.github.henrybanana.sepay.core.security;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.github.henrybanana.sepay.core.exception.SepaySignatureException;
import com.github.henrybanana.sepay.core.util.ConstantTimeComparator;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Verifies SePay HMAC-SHA256 webhook signatures.
 */
public final class HmacSha256Verifier implements SepaySignatureVerifier {

    private static final String SIGNATURE_PREFIX = "sha256=";

    private final long toleranceSeconds;
    private final Clock clock;

    /**
     * Creates a verifier using the system UTC clock.
     *
     * @param toleranceSeconds allowed timestamp skew in seconds
     */
    public HmacSha256Verifier(long toleranceSeconds) {
        this(toleranceSeconds, Clock.systemUTC());
    }

    /**
     * Creates a verifier using a caller-supplied clock.
     *
     * @param toleranceSeconds allowed timestamp skew in seconds
     * @param clock clock used to validate timestamp freshness
     */
    public HmacSha256Verifier(long toleranceSeconds, Clock clock) {
        this.toleranceSeconds = toleranceSeconds;
        this.clock = clock;
    }

    /**
     * Verifies the SePay HMAC format {@code HMAC(secret, timestamp + "." + rawBody)}.
     *
     * @param rawBody raw HTTP request body
     * @param signatureHeader {@code X-SePay-Signature} header value
     * @param timestampHeader {@code X-SePay-Timestamp} header value
     * @param secret HMAC secret
     * @return {@code true} when the signature is valid and timestamp is fresh
     */
    @Override
    public boolean verify(String rawBody, String signatureHeader, String timestampHeader, String secret) {
        if (rawBody == null || signatureHeader == null || timestampHeader == null || secret == null || secret.isBlank()) {
            return false;
        }

        long timestamp;
        try {
            timestamp = Long.parseLong(timestampHeader);
        } catch (NumberFormatException e) {
            return false;
        }

        long now = Instant.now(clock).getEpochSecond();
        if (Math.abs(now - timestamp) > toleranceSeconds) {
            return false;
        }

        String signedPayload = timestampHeader + "." + rawBody;
        String expected = computeHmac(secret, signedPayload);
        String received = signatureHeader.startsWith(SIGNATURE_PREFIX)
                ? signatureHeader.substring(SIGNATURE_PREFIX.length())
                : signatureHeader;
        return ConstantTimeComparator.equals(expected, received);
    }

    private static String computeHmac(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(UTF_8)));
        } catch (Exception e) {
            throw new SepaySignatureException("HMAC-SHA256 computation failed", e);
        }
    }
}
