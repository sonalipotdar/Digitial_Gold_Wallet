
package com.digitalgoldvault.DTO;

import com.digitalgoldvault.Entity.Addresses;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VendorBranchViewResponse {

    private Integer branchId;

    private Integer vendorId;

    private String vendorName;

    private BigDecimal quantity;

    private LocalDateTime createdAt;

    private Addresses address;
}
