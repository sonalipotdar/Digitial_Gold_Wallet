package com.digitalgoldvault.Entity.Enum;

import jakarta.persistence.EnumeratedValue;

public enum PaymentMethod {
    CREDIT_CARD("Credit Card"),
    DEBIT_CARD("Debit Card"),
    GOOGLE_PAY("Google Pay"),
    AMAZON_PAY("Amazon Pay"),
    PHONE_PE("PhonePe"),
    PAYTM("Paytm"),
    BANK_TRANSFER("Bank Transfer");

    @EnumeratedValue
    private final String value;

    PaymentMethod(String value) {
        this.value = value;
    }
}
