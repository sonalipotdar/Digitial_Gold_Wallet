package com.digitalgoldvault.Entity.Enum;

import jakarta.persistence.EnumeratedValue;

public enum TransactionType {

    CREDITED_TO_WALLET("Credited to wallet"),
    DEBITED_FROM_WALLET("Debited from wallet");

    @EnumeratedValue
    private final String value;

    TransactionType(String value) {
        this.value = value;
    }
}
