
package com.digitalgoldvault.DTO;

import com.digitalgoldvault.Entity.Enum.PaymentMethod;
import com.digitalgoldvault.Entity.Enum.PaymentStatus;
import com.digitalgoldvault.Entity.Enum.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PaymentHistoryDTO(

        Integer userId,

        String name,

        String email,

        List<PaymentDetails> payments

) {

    public record PaymentDetails(

            BigDecimal amount,

            PaymentStatus paymentStatus,

            TransactionType transactionType,

            PaymentMethod paymentMethod,

            LocalDateTime CreatedAt

    ) {
    }
}
