package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.VendorBranchViewResponse;
import com.digitalgoldvault.Service.VendorBranchViewService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sonali")
public class VendorBranchViewController {

    private final VendorBranchViewService branchService;

    public VendorBranchViewController(
            VendorBranchViewService branchService) {
        this.branchService = branchService;
    }

    @GetMapping("/vendors/{vendorId}/branches")
    public ResponseEntity<List<VendorBranchViewResponse>> getBranchesByVendor(
            @PathVariable Integer vendorId) {

        return branchService.getBranchesByVendor(vendorId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}