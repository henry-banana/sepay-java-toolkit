package com.github.henrybanana.sepay.core.exception;

/**
 * Raised when a SePay webhook payload cannot be parsed or normalized.
 */
public class SepayPayloadException extends RuntimeException {

    /**
     * Creates a payload exception with a safe message.
     *
     * @param message safe error message that must not include raw webhook body
     */
    public SepayPayloadException(String message) {
        super(message);
    }

    /**
     * Creates a payload exception with a safe message and cause.
     *
     * @param message safe error message that must not include raw webhook body
     * @param cause original failure cause
     */
    public SepayPayloadException(String message, Throwable cause) {
        super(message, cause);
    }
}
