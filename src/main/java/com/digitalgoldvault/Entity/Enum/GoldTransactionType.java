package com.digitalgoldvault.Entity.Enum;

import jakarta.persistence.EnumeratedValue;

public enum GoldTransactionType {

    BUY("Buy"),
    SELL("Sell"),
    CONVERT_TO_PHYSICAL("Convert to Physical");

    @EnumeratedValue
    private final String value;

    GoldTransactionType(String value) {
        this.value = value;
    }
}
