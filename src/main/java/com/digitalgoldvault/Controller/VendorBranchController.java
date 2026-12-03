package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.*;
import com.digitalgoldvault.Service.VendorBranchService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendor-branches")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VendorBranchController {

    private final VendorBranchService branchService;


    // GET ALL BRANCHES
    @GetMapping
    public ResponseEntity<Page<VendorBranchResponse>> getAllBranches(

            @RequestParam(required = false) String search,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 100) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                branchService.getAllBranches(search, page, size)
        );
    }


    // VIEW ONE BRANCH
    @GetMapping("/{id}")
    public ResponseEntity<VendorBranchResponse> viewBranch(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                branchService.getBranchById(id)
        );
    }


    // ADD NEW BRANCH
    @PostMapping
    public ResponseEntity<VendorBranchResponse> addBranch(
            @Valid @RequestBody VendorBranchRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(branchService.addBranch(request));
    }


    // EDIT EXISTING BRANCH
    @PutMapping("/{id}")
    public ResponseEntity<VendorBranchResponse> editBranch(

            @PathVariable Integer id,

            @Valid @RequestBody VendorBranchRequest request) {

        return ResponseEntity.ok(
                branchService.updateBranch(id, request)
        );
    }
}