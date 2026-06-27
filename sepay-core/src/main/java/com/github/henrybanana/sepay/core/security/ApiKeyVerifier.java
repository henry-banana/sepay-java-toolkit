package com.github.henrybanana.sepay.core.security;

import com.github.henrybanana.sepay.core.util.ConstantTimeComparator;

/**
 * Verifies SePay API key authorization headers.
 */
public final class ApiKeyVerifier implements SepaySignatureVerifier {

    private static final String API_KEY_PREFIX = "Apikey ";

    /**
     * Verifies {@code Authorization: Apikey <key>}.
     *
     * @param rawBody ignored for API key mode
     * @param signatureHeader authorization header value
     * @param timestampHeader ignored for API key mode
     * @param secret expected API key
     * @return {@code true} when the header contains the expected API key
     */
    @Override
    public boolean verify(String rawBody, String signatureHeader, String timestampHeader, String secret) {
        if (signatureHeader == null || secret == null || secret.isBlank()) {
            return false;
        }
        if (!signatureHeader.startsWith(API_KEY_PREFIX)) {
            return false;
        }
        String received = signatureHeader.substring(API_KEY_PREFIX.length());
        return ConstantTimeComparator.equals(secret, received);
    }
}
