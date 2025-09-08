package com.gubsky.credit_scoring_service.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

public enum Decision {
    APPROVED,
    REJECTED,
    UNKNOWN;

    @JsonValue
    public String toValue() { return name(); }

    @JsonCreator
    public static Decision from(String v) {
        if (v == null || v.isBlank()) return UNKNOWN;
        try {
            return Decision.valueOf(v.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return UNKNOWN;
        }
    }
}