package com.digitalgoldvault.DTO;

import lombok.*;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VendorBranchRequest {

    @NotNull(message = "Vendor ID is required")
    private Long vendorId;

    @NotNull(message = "Address ID is required")
    private Integer addressId;

    @NotNull(message = "Gold quantity is required")
    @DecimalMin(value = "0.00",
            message = "Quantity cannot be negative")
    private BigDecimal quantity;
}