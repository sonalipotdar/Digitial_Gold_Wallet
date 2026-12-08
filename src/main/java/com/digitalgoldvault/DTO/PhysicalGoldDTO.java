package com.digitalgoldvault.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PhysicalGoldDTO(
        Integer userId,
        String name,
        String email,
        BigDecimal balance,
        BigDecimal totalPhysicalGold,
        List<TransactionDetails> transactions
) {

    public record TransactionDetails(
            Integer transactionId,
            Integer branchId,
            String branchName,
            BigDecimal quantity,
            String deliveryAddress,
            LocalDateTime createdAt
    ) {
    }
}