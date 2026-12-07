
package com.digitalgoldvault.Service;

import com.digitalgoldvault.Entity.VendorBranch;
import com.digitalgoldvault.Repository.VendorBranchRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VendorBranchService {

    private final VendorBranchRepository vendorBranchRepository;

    // Constructor Injection
    public VendorBranchService(
            VendorBranchRepository vendorBranchRepository) {
        this.vendorBranchRepository = vendorBranchRepository;
    }

    // Add Vendor Branch
    public VendorBranch addVendorBranch(VendorBranch branch) {
        return vendorBranchRepository.save(branch);
    }

    // Get All Vendor Branches
    public Page<VendorBranch> getAllVendorBranches(Pageable pageable) {
        return vendorBranchRepository.findAll(pageable);
    }

    // Get Vendor Branch By ID
    public Optional<VendorBranch> getBranchById(Integer id) {
        return vendorBranchRepository.findById(id);
    }

    // Get Branches By Vendor ID
    public List<VendorBranch> getBranchesByVendorId(Long vendorId) {
        return vendorBranchRepository.findByVendor_VendorId(vendorId);
    }

    // Update Vendor Branch
    public VendorBranch updateVendorBranch(
            Integer id, VendorBranch branch) {

        VendorBranch existingBranch =
                vendorBranchRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Vendor branch not found"));

        existingBranch.setVendor(branch.getVendor());
        existingBranch.setAddress(branch.getAddress());
        existingBranch.setQuantity(branch.getQuantity());

        return vendorBranchRepository.save(existingBranch);
    }

    // Delete Vendor Branch
    public void deleteVendorBranch(Integer id) {

        if (!vendorBranchRepository.existsById(id)) {
            throw new RuntimeException("Vendor branch not found");
        }

        vendorBranchRepository.deleteById(id);
    }
}
