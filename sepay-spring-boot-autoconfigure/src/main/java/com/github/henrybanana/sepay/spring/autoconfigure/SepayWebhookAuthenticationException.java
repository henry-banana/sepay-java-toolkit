package com.github.henrybanana.sepay.spring.autoconfigure;

/**
 * Raised when an inbound SePay webhook fails SDK authentication.
 */
public class SepayWebhookAuthenticationException extends RuntimeException {

    /**
     * Creates an authentication exception with a safe message.
     *
     * @param message safe message that must not contain secrets or raw body
     */
    public SepayWebhookAuthenticationException(String message) {
        super(message);
    }
}
