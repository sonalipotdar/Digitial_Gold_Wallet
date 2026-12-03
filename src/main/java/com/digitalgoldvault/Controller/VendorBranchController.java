
package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.*;
import com.digitalgoldvault.Entity.Addresses;
import com.digitalgoldvault.Entity.Vendor;
import com.digitalgoldvault.Entity.VendorBranch;
import com.digitalgoldvault.Service.VendorBranchService;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendor-branches")
public class VendorBranchController {


    private final VendorBranchService branchService;

    public VendorBranchController(VendorBranchService branchService) {
        this.branchService = branchService;
    }

    // Get all branches
    @GetMapping
    public ResponseEntity<Page<VendorBranchResponse>> getAllBranches(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<VendorBranch> branches = branchService.getAllVendorBranches(
                search,
                PageRequest.of(page, size)
        );

        return ResponseEntity.ok(branches.map(this::toResponse));
    }

    // View one branch
    @GetMapping("/{id}")
    public ResponseEntity<VendorBranchResponse> viewBranch(
            @PathVariable Integer id) {
        return branchService.getBranchById(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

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
    // Add new branch
