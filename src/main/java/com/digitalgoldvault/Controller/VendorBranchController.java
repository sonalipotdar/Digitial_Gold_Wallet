
package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.*;
import com.digitalgoldvault.Service.VendorBranchService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendor-branches")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VendorBranchController {

    private final VendorBranchService branchService;

    // Get all branches
    @GetMapping
    public ResponseEntity<Page<VendorBranchResponse>> getAllBranches(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                branchService.getAllBranches(search, page, size)
        );
    }

    // View one branch
    @GetMapping("/{id}")
    public ResponseEntity<VendorBranchResponse> viewBranch(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                branchService.getBranchById(id)
        );
    }
}
    // Add new branch

