package com.github.henrybanana.sepay.core.model;

import java.util.Locale;

/**
 * Known SePay transfer types.
 */
public enum SepayTransferType {
    /**
     * Money entering the account.
     */
    IN("in"),

    /**
     * Money leaving the account.
     */
    OUT("out"),

    /**
     * Any value not recognized by this SDK version.
     */
    UNKNOWN("");

    private final String wireValue;

    SepayTransferType(String wireValue) {
        this.wireValue = wireValue;
    }

    /**
     * Converts a SePay wire value to a known enum value.
     *
     * @param value transfer type value from SePay
     * @return matching enum value, or {@link #UNKNOWN}
     */
    public static SepayTransferType fromValue(String value) {
        if (value == null) {
            return UNKNOWN;
        }
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "in" -> IN;
            case "out" -> OUT;
            default -> UNKNOWN;
        };
    }

    /**
     * Returns the SePay wire value for this enum.
     *
     * @return SePay wire value
     */
    public String wireValue() {
        return wireValue;
    }
}
