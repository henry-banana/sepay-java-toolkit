package com.github.henrybanana.sepay.spring.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for SePay webhook verification.
 */
@ConfigurationProperties(prefix = "sepay.webhook")
public class SepayWebhookProperties {

    private boolean enabled = true;
    private AuthMode authMode = AuthMode.HMAC_SHA256;
    private String secret;
    private String apiKey;
    private long timestampToleranceSeconds = 300;

    /**
     * Supported inbound SePay authentication modes.
     */
    public enum AuthMode {
        /**
         * Verify {@code X-SePay-Signature} using HMAC-SHA256.
         */
        HMAC_SHA256,

        /**
         * Verify {@code Authorization: Apikey <key>}.
         */
        API_KEY,

        /**
         * Accept all requests. Intended only for local development.
         */
        NONE
    }

    /**
     * Returns whether SDK auto-configuration is enabled.
     *
     * @return enabled flag
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Sets whether SDK auto-configuration is enabled.
     *
     * @param enabled enabled flag
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Returns the authentication mode.
     *
     * @return authentication mode
     */
    public AuthMode getAuthMode() {
        return authMode;
    }

    /**
     * Sets the authentication mode.
     *
     * @param authMode authentication mode
     */
    public void setAuthMode(AuthMode authMode) {
        this.authMode = authMode;
    }

    /**
     * Returns the HMAC secret for HMAC mode.
     *
     * @return HMAC secret
     */
    public String getSecret() {
        return secret;
    }

    /**
     * Sets the HMAC secret for HMAC mode.
     *
     * @param secret HMAC secret
     */
    public void setSecret(String secret) {
        this.secret = secret;
    }

    /**
     * Returns the expected API key for API key mode.
     *
     * @return API key
     */
    public String getApiKey() {
        return apiKey;
    }

    /**
     * Sets the expected API key for API key mode.
     *
     * @param apiKey API key
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Returns allowed timestamp skew for HMAC verification.
     *
     * @return allowed timestamp skew in seconds
     */
    public long getTimestampToleranceSeconds() {
        return timestampToleranceSeconds;
    }

    /**
     * Sets allowed timestamp skew for HMAC verification.
     *
     * @param timestampToleranceSeconds allowed timestamp skew in seconds
     */
    public void setTimestampToleranceSeconds(long timestampToleranceSeconds) {
        this.timestampToleranceSeconds = timestampToleranceSeconds;
    }
}
