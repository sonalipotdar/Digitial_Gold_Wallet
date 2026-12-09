package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.VendorDetailsDTO;
import com.digitalgoldvault.Entity.Vendor;
import com.digitalgoldvault.Service.VendorService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sonali")
public class VendorController {

    private final VendorService vendorService;

    public VendorController(
            VendorService vendorService
    ) {
        this.vendorService = vendorService;
    }


    // ==========================================
    // ADD VENDOR
    // ==========================================

    @PostMapping
    public ResponseEntity<Vendor> addVendor(
            @RequestBody Vendor vendor
    ) {

        Vendor savedVendor =
                vendorService.addVendor(vendor);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedVendor);
    }


    // ==========================================
    // GET ALL VENDORS
    // USED BY ALTAMASH'S VENDOR DROPDOWN
    // ==========================================

    @GetMapping("/vendors")
    public ResponseEntity<List<Vendor>> getAllVendors() {

        return ResponseEntity.ok(
                vendorService.getAllVendors()
        );
    }


    // ==========================================
    // GET VENDORS WITH SEARCH AND PAGINATION
    // ==========================================

    @GetMapping("/vendors/page")
    public ResponseEntity<Page<Vendor>> getVendorsPage(

            @RequestParam(
                    name = "page",
                    defaultValue = "0"
            )
            int page,

            @RequestParam(
                    name = "size",
                    defaultValue = "10"
            )
            int size,

            @RequestParam(
                    name = "search",
                    defaultValue = ""
            )
            String search

    ) {

        // Validate pagination parameters.

        int safePage = Math.max(page, 0);

        int safeSize = Math.min(
                Math.max(size, 1),
                100
        );

        // Create pageable object.

        Pageable pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by("vendorId").ascending()
        );

        // Return filtered and paginated records.

        return ResponseEntity.ok(
                vendorService.getVendorsPage(
                        search,
                        pageable
                )
        );
    }


    // ==========================================
    // UPDATE VENDOR
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<Vendor> updateVendor(

            @PathVariable("id") Integer id,

            @RequestBody Vendor vendor

    ) {

        return ResponseEntity.ok(
                vendorService.updateVendor(
                        id,
                        vendor
                )
        );
    }


    // ==========================================
    // GET VENDOR BRANCH DETAILS
    // ==========================================

    @GetMapping("/{vendorId}/branches")
    public ResponseEntity<VendorDetailsDTO>
    getVendorDetails(

            @PathVariable("vendorId") Integer vendorId

    ) {

        return ResponseEntity.ok(
                vendorService.getVendorDetails(
                        vendorId
                )
        );
    }

}