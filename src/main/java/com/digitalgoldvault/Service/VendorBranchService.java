
package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.VendorBranchResponse;
import com.digitalgoldvault.Entity.VendorBranch;
import com.digitalgoldvault.Entity.Vendor;
import com.digitalgoldvault.Entity.Addresses;
import com.digitalgoldvault.Repository.VendorBranchRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;

@Service
@RequiredArgsConstructor
public class VendorBranchService {

    private final VendorBranchRepository branchRepository;

    // Get all branches with search and pagination
    public Page<VendorBranchResponse> getAllBranches(
            String search, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<VendorBranch> branches;

        if (search == null || search.isBlank()) {
            branches = branchRepository.findAll(pageable);
        } else {
            try {
                int id = Integer.parseInt(search.trim());

                branches = branchRepository
                        .findByBranchIdOrVendor_VendorIdOrAddress_Id(
                                id, (long) id, id, pageable);

            } catch (NumberFormatException e) {
                branches = Page.empty(pageable);
            }
        }

        return branches.map(this::convertToResponse);
    }

    // Get one branch using branch ID
    public VendorBranchResponse getBranchById(Integer id) {

        VendorBranch branch = branchRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found"));

        return convertToResponse(branch);
    }

    // Convert branch details into response format
    private VendorBranchResponse convertToResponse(
            VendorBranch branch) {

        Vendor vendor = branch.getVendor();
        Addresses address = branch.getAddress();

        return new VendorBranchResponse(
                branch.getBranchId(),
                vendor.getVendorId(),
                vendor.getVendorName(),
                address.getId(),
                address.getStreet(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                branch.getQuantity(),
                branch.getCreatedAt()
        );
    }
}
