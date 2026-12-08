package com.digitalgoldvault.DTO;

import java.util.List;

public record VendorDetailsDTO(

        Integer vendorId,
        String vendorName,
        String contactEmail,
        List<VendorBranchResponse> branches

) {
}