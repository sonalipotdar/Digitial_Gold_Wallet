
package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.*;
import com.digitalgoldvault.Entity.Addresses;
import com.digitalgoldvault.Entity.Vendor;
import com.digitalgoldvault.Entity.VendorBranch;
import com.digitalgoldvault.Service.VendorBranchService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendor-branches")
public class VendorBranchController {

    private final VendorBranchService branchService;

    public VendorBranchController(VendorBranchService branchService) {
        this.branchService = branchService;
    }

    // Get all branches with pagination
    @GetMapping
    public ResponseEntity<Page<VendorBranchResponse>> getAllBranches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<VendorBranch> branches =
                branchService.getAllVendorBranches(
                        PageRequest.of(page, size));

        return ResponseEntity.ok(branches.map(this::toResponse));
    }

    // View one branch by ID
    @GetMapping("/{id}")
    public ResponseEntity<VendorBranchResponse> viewBranch(
            @PathVariable Integer id) {

        return branchService.getBranchById(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get all branches belonging to a particular vendor
    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<VendorBranchResponse>> getBranchesByVendorId(
            @PathVariable Long vendorId) {

        List<VendorBranch> branches =
                branchService.getBranchesByVendorId(vendorId);

        return ResponseEntity.ok(
                branches.stream()
                        .map(this::toResponse)
                        .toList()
        );
    }

    // Add new branch
    @PostMapping
    public ResponseEntity<VendorBranchResponse> addBranch(
            @RequestBody VendorBranch branch) {

        VendorBranch savedBranch = branchService.addVendorBranch(branch);

        return ResponseEntity.ok(toResponse(savedBranch));
    }

    // Update branch
    @PutMapping("/{id}")
    public ResponseEntity<VendorBranchResponse> updateBranch(
            @PathVariable Integer id,
            @RequestBody VendorBranch branch) {

        VendorBranch updatedBranch =
                branchService.updateVendorBranch(id, branch);

        return ResponseEntity.ok(toResponse(updatedBranch));
    }

    // Delete branch
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBranch(
            @PathVariable Integer id) {

        branchService.deleteVendorBranch(id);

        return ResponseEntity.ok("Vendor branch deleted successfully");
    }

    // Convert Entity into DTO
    private VendorBranchResponse toResponse(VendorBranch branch) {

        Vendor vendor = branch.getVendor();
        Addresses address = branch.getAddress();

        return new VendorBranchResponse(
                branch.getBranchId(),
                vendor != null ? vendor.getVendorId() : null,
                vendor != null ? vendor.getVendorName() : null,
                address != null ? address.getId() : null,
                address != null ? address.getStreet() : null,
                address != null ? address.getCity() : null,
                address != null ? address.getState() : null,
                address != null ? address.getPostalCode() : null,
                address != null ? address.getCountry() : null,
                branch.getQuantity(),
                branch.getCreatedAt()
        );
    }
}
