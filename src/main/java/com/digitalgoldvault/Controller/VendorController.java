
package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.VendorDetailsDTO;
import com.digitalgoldvault.Entity.Vendor;
import com.digitalgoldvault.Service.VendorService;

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
    // ==========================================

    @GetMapping("/vendors")
    public ResponseEntity<List<Vendor>> getAllVendors() {

        return ResponseEntity.ok(

                vendorService.getAllVendors()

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
