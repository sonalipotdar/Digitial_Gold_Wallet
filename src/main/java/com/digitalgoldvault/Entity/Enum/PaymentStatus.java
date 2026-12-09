package com.digitalgoldvault.Entity.Enum;

import jakarta.persistence.EnumeratedValue;

public enum PaymentStatus {
    SUCCESS("Success"),
    FAILED("Failed");

    @EnumeratedValue
    private final String value;

    PaymentStatus(String value) {
        this.value = value;
    }
}
