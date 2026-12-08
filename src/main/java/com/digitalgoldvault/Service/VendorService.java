
package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.VendorDetailsDTO;
import com.digitalgoldvault.DTO.VendorBranchResponse;
import com.digitalgoldvault.Entity.Vendor;
import com.digitalgoldvault.Repository.VendorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;

    private final VendorBranchService vendorBranchService;

    public VendorService(
            VendorRepository vendorRepository,
            VendorBranchService vendorBranchService
    ) {

        this.vendorRepository = vendorRepository;

        this.vendorBranchService = vendorBranchService;
    }


    // ==========================================
    // ADD VENDOR
    // ==========================================

    @Transactional
    public Vendor addVendor(Vendor vendor) {

        if (
                vendor.getContactEmail() != null &&
                        vendorRepository.existsByContactEmail(
                                vendor.getContactEmail()
                        )
        ) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vendor email already exists"
            );
        }

        return vendorRepository.save(vendor);
    }


    // ==========================================
    // GET ALL VENDORS
    // ==========================================

    public List<Vendor> getAllVendors() {

        return vendorRepository.findAll();
    }


    // ==========================================
    // GET VENDOR BY ID
    // ==========================================

    public Optional<Vendor> getVendorById(Integer id) {

        return vendorRepository.findById(id);
    }


    // ==========================================
    // UPDATE VENDOR
    // ==========================================

    @Transactional
    public Vendor updateVendor(
            Integer id,
            Vendor vendor
    ) {

        Vendor existingVendor = vendorRepository.findById(id)

                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Vendor not found"
                        )
                );

        // Check duplicate email

        if (

                vendor.getContactEmail() != null &&

                        !vendor.getContactEmail().equals(
                                existingVendor.getContactEmail()
                        ) &&

                        vendorRepository.existsByContactEmail(
                                vendor.getContactEmail()
                        )

        ) {

            throw new ResponseStatusException(

                    HttpStatus.CONFLICT,

                    "Vendor email already exists"

            );
        }

        // Update vendor information

        existingVendor.setVendorName(
                vendor.getVendorName()
        );

        existingVendor.setDescription(
                vendor.getDescription()
        );

        existingVendor.setContactPersonName(
                vendor.getContactPersonName()
        );

        existingVendor.setContactEmail(
                vendor.getContactEmail()
        );

        existingVendor.setContactPhone(
                vendor.getContactPhone()
        );

        existingVendor.setWebsiteUrl(
                vendor.getWebsiteUrl()
        );

        existingVendor.setTotalGoldQuantity(
                vendor.getTotalGoldQuantity()
        );

        existingVendor.setCurrentGoldPrice(
                vendor.getCurrentGoldPrice()
        );

        return vendorRepository.save(existingVendor);
    }


    // ==========================================
    // GET VENDOR WITH ALL BRANCHES
    // ==========================================

    @Transactional(readOnly = true)
    public VendorDetailsDTO getVendorDetails(
            Integer vendorId
    ) {

        // Fetch selected vendor

        Vendor vendor = vendorRepository.findById(vendorId)

                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Vendor not found"
                        )
                );

        // Reuse existing VendorBranchService

        List<VendorBranchResponse> branches =

                vendorBranchService.getBranchesByVendor(
                        vendorId
                );

        // Return vendor and branch details

        return new VendorDetailsDTO(

                vendor.getVendorId(),

                vendor.getVendorName(),

                vendor.getContactEmail(),

                branches

        );
    }

}
