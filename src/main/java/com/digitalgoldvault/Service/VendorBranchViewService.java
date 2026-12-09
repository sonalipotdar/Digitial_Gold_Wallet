package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.VendorBranchViewResponse;
import com.digitalgoldvault.Entity.VendorBranch;
import com.digitalgoldvault.Repository.VendorBranchViewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class VendorBranchViewService {

    private final VendorBranchViewRepository branchRepository;

    public VendorBranchViewService(VendorBranchViewRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    @Transactional(readOnly = true)
    public Optional<List<VendorBranchViewResponse>> getBranchesByVendor(Integer vendorId) {
        List<VendorBranch> branches = branchRepository.findAllByVendor_VendorId(vendorId);

        if (branches.isEmpty()) {
            return Optional.empty();
        }

        List<VendorBranchViewResponse> response = branches.stream()
                .map(branch -> VendorBranchViewResponse.builder()
                        .branchId(branch.getBranchId())
                        .vendorId(branch.getVendor() != null ? branch.getVendor().getVendorId() : vendorId)
                        .vendorName(branch.getVendor() != null ? branch.getVendor().getVendorName() : null)
                        .quantity(branch.getQuantity())
                        .createdAt(branch.getCreatedAt())
                        .address(branch.getAddress())
                        .build())
                .toList();

        return Optional.of(response);
    }
}