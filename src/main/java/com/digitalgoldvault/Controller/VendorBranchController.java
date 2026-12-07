package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.VendorBranchDetailResponse;
import com.digitalgoldvault.DTO.VendorBranchRequest;
import com.digitalgoldvault.DTO.VendorBranchResponse;
import com.digitalgoldvault.Service.VendorBranchService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendor-branches")
@CrossOrigin(origins = "*")
public class VendorBranchController {

    private final VendorBranchService branchService;

    public VendorBranchController(VendorBranchService branchService) {
        this.branchService = branchService;
    }

    // Get all branches with pagination and search
    @GetMapping
    public ResponseEntity<Page<VendorBranchResponse>> getAllBranches(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(required = false) String search) {

        PageRequest pageRequest = PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Direction.ASC, "branchId")
        );

        return ResponseEntity.ok(
                branchService.getAllVendorBranches(search, pageRequest)
        );
    }

    // View branch with transaction history
    @GetMapping("/{id}")
    public ResponseEntity<VendorBranchDetailResponse> viewBranch(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                branchService.getBranchDetails(id)
        );
    }

    // Add new vendor branch
    @PostMapping
    public ResponseEntity<VendorBranchResponse> addBranch(
            @Valid @RequestBody VendorBranchRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(branchService.addVendorBranch(request));
    }

    // Edit existing vendor branch
    @PutMapping("/{id}")
    public ResponseEntity<VendorBranchResponse> updateBranch(
            @PathVariable Integer id,
            @Valid @RequestBody VendorBranchRequest request) {

        return ResponseEntity.ok(
                branchService.updateVendorBranch(id, request)
        );
    }
}