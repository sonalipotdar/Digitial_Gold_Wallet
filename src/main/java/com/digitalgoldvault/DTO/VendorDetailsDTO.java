package com.digitalgoldvault.DTO;

import java.util.List;

public record VendorDetailsDTO(

        Integer vendorId,
        String vendorName,
        String contactEmail,
        String description,
        String websiteUrl,
        List<VendorBranchResponse> branches

) {
}