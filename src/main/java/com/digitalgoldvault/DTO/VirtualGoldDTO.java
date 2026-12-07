package com.digitalgoldvault.DTO;


import java.math.BigDecimal;

public record VirtualGoldDTO(
        Integer userId,
        String name,
        String email,
        BigDecimal balance,
        BigDecimal totalGoldHoldings
) {
}
