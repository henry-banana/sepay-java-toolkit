package com.github.henrybanana.sepay.core.exception;

/**
 * Raised when SDK code cannot compute a webhook signature.
 */
public class SepaySignatureException extends RuntimeException {

    /**
     * Creates a signature exception with a safe message and cause.
     *
     * @param message safe error message that must not include secrets
     * @param cause original failure cause
     */
    public SepaySignatureException(String message, Throwable cause) {
        super(message, cause);
    }
}
