package com.github.henrybanana.sepay.core.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ApiKeyVerifierTest {

    private final ApiKeyVerifier verifier = new ApiKeyVerifier();
    private static final String EXPECTED_VALUE = ApiKeyVerifierTest.class.getName();

    @Test
    void verify_whenValidApiKey_thenReturnsTrue() {
        boolean result = verifier.verify("{}", "Apikey " + EXPECTED_VALUE, null, EXPECTED_VALUE);

        assertThat(result).isTrue();
    }

    @Test
    void verify_whenInvalidApiKey_thenReturnsFalse() {
        boolean result = verifier.verify("{}", "Apikey " + EXPECTED_VALUE + ".wrong", null, EXPECTED_VALUE);

        assertThat(result).isFalse();
    }

    @Test
    void verify_whenAuthorizationHeaderMissing_thenReturnsFalse() {
        boolean result = verifier.verify("{}", null, null, EXPECTED_VALUE);

        assertThat(result).isFalse();
    }

    @Test
    void verify_whenAuthorizationPrefixIsWrong_thenReturnsFalse() {
        boolean result = verifier.verify("{}", "Bearer " + EXPECTED_VALUE, null, EXPECTED_VALUE);

        assertThat(result).isFalse();
    }
}
