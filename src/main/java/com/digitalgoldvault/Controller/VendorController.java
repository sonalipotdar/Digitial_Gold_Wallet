
package com.digitalgoldvault.Controller;

import com.digitalgoldvault.Entity.Vendor;
import com.digitalgoldvault.Repository.VendorRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendors")
public class VendorController {

    private final VendorRepository vendorRepository;

    public VendorController(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    // 1. Add Vendor
    @PostMapping
    public ResponseEntity<?> addVendor(@RequestBody Vendor vendor) {

        if (vendor.getContactEmail() != null &&
                vendorRepository.existsByContactEmail(vendor.getContactEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Vendor email already exists");
        }

        Vendor savedVendor = vendorRepository.save(vendor);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedVendor);
    }

    // 2. Get All Vendors
    @GetMapping
    public ResponseEntity<List<Vendor>> getAllVendors() {

        return ResponseEntity.ok(vendorRepository.findAll());
    }

    // 3. Get Vendor By ID
    @GetMapping("/{id}")
    public ResponseEntity<Vendor> getVendorById(@PathVariable Integer id) {

        return vendorRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 4. Update Vendor
    @PutMapping("/{id}")
    public ResponseEntity<?> updateVendor(
            @PathVariable Integer id,
            @RequestBody Vendor vendor) {

        return vendorRepository.findById(id)
                .map(existingVendor -> {

                    existingVendor.setVendorName(vendor.getVendorName());
                    existingVendor.setDescription(vendor.getDescription());
                    existingVendor.setContactPersonName(vendor.getContactPersonName());
                    existingVendor.setContactEmail(vendor.getContactEmail());
                    existingVendor.setContactPhone(vendor.getContactPhone());
                    existingVendor.setWebsiteUrl(vendor.getWebsiteUrl());
                    existingVendor.setTotalGoldQuantity(vendor.getTotalGoldQuantity());
                    existingVendor.setCurrentGoldPrice(vendor.getCurrentGoldPrice());

                    Vendor updatedVendor =
                            vendorRepository.save(existingVendor);

                    return ResponseEntity.ok(updatedVendor);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. Delete Vendor
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVendor(@PathVariable Integer id) {

        if (!vendorRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        vendorRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
