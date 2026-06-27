package com.github.henrybanana.sepay.core.util;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.MessageDigest;

/**
 * Constant-time comparison utilities for webhook secrets and signatures.
 */
public final class ConstantTimeComparator {

    private ConstantTimeComparator() {
    }

    /**
     * Compares two strings using {@link MessageDigest#isEqual(byte[], byte[])}.
     *
     * @param expected expected value
     * @param received received value
     * @return {@code true} when values match
     */
    public static boolean equals(String expected, String received) {
        if (expected == null || received == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(UTF_8), received.getBytes(UTF_8));
    }
}
