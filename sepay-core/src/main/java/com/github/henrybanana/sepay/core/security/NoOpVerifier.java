package com.github.henrybanana.sepay.core.security;

/**
 * Development-only verifier that accepts every request.
 */
public final class NoOpVerifier implements SepaySignatureVerifier {

    /**
     * Always returns {@code true}. Use only for local tests.
     *
     * @param rawBody ignored
     * @param signatureHeader ignored
     * @param timestampHeader ignored
     * @param secret ignored
     * @return always {@code true}
     */
    @Override
    public boolean verify(String rawBody, String signatureHeader, String timestampHeader, String secret) {
        return true;
    }
}
