
package com.digitalgoldvault.Service;

import com.digitalgoldvault.Entity.Vendor;
import com.digitalgoldvault.Repository.VendorRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;

    public VendorService(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    // Add Vendor
    public Vendor addVendor(Vendor vendor) {
        if (vendor.getContactEmail() != null &&
                vendorRepository.existsByContactEmail(
                        vendor.getContactEmail())) {
            throw new RuntimeException("Vendor email already exists");
        }

        return vendorRepository.save(vendor);
    }

    // Get All Vendors
    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    // Get Vendor By ID
    public Optional<Vendor> getVendorById(Integer id) {
        return vendorRepository.findById(id);
    }

    // Update Vendor
    public Vendor updateVendor(Integer id, Vendor vendor) {
        Vendor existingVendor = vendorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Vendor not found"));

        if (vendor.getContactEmail() != null &&
                !vendor.getContactEmail().equals(
                        existingVendor.getContactEmail()) &&
                vendorRepository.existsByContactEmail(
                        vendor.getContactEmail())) {
            throw new RuntimeException("Vendor email already exists");
        }

        existingVendor.setVendorName(vendor.getVendorName());
        existingVendor.setDescription(vendor.getDescription());
        existingVendor.setContactPersonName(vendor.getContactPersonName());
        existingVendor.setContactEmail(vendor.getContactEmail());
        existingVendor.setContactPhone(vendor.getContactPhone());
        existingVendor.setWebsiteUrl(vendor.getWebsiteUrl());
        existingVendor.setTotalGoldQuantity(vendor.getTotalGoldQuantity());
        existingVendor.setCurrentGoldPrice(vendor.getCurrentGoldPrice());

        return vendorRepository.save(existingVendor);
    }

    // Delete Vendor
    public void deleteVendor(Integer id) {
        if (!vendorRepository.existsById(id)) {
            throw new RuntimeException("Vendor not found");
        }

        vendorRepository.deleteById(id);
    }
}
