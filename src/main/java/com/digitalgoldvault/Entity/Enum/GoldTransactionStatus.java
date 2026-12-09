package com.digitalgoldvault.Entity.Enum;

import jakarta.persistence.EnumeratedValue;

public enum GoldTransactionStatus {
    SUCCESS("Success"),
    FAILED("Failed");

    @EnumeratedValue
    private final String value;

    GoldTransactionStatus(String value) {
        this.value = value;
    }
}
