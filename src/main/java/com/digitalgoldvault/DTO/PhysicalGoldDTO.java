package com.digitalgoldvault.DTO;

import java.math.BigDecimal;

public record PhysicalGoldDTO(
        Integer userId,
        String name,
        String email,
        BigDecimal balance,
        BigDecimal totalPhysicalGold
) {}