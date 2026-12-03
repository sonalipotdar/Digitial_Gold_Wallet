package com.digitalgoldvault.DTO;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VendorBranchResponse {

    private Integer branchId;

    private Integer vendorId;
    private String vendorName;

    private Integer addressId;
    private String street;
    private String city;
    private String state;
    private String postalCode;
    private String country;

    private BigDecimal quantity;

    private LocalDateTime createdAt;
}