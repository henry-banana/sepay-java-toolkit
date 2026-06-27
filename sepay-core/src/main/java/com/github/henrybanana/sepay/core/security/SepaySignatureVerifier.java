package com.github.henrybanana.sepay.core.security;

/**
 * Verifies SePay webhook authentication data.
 */
public interface SepaySignatureVerifier {

    /**
     * Verifies a SePay webhook request.
     *
     * @param rawBody raw HTTP request body, unchanged from the inbound request
     * @param signatureHeader signature or authorization header value, depending on verifier mode
     * @param timestampHeader timestamp header value for timestamp-aware verifier modes
     * @param secret verifier secret or API key
     * @return {@code true} when the request is authentic
     */
    boolean verify(String rawBody, String signatureHeader, String timestampHeader, String secret);
}
