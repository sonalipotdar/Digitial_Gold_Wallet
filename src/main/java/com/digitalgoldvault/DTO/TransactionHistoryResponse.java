package com.digitalgoldvault.DTO;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistoryResponse {

    private Integer transactionId;
    private Integer userId;
    private String transactionType;
    private String transactionStatus;
    private BigDecimal quantity;
    private BigDecimal amount;
    private LocalDateTime createdAt;
}