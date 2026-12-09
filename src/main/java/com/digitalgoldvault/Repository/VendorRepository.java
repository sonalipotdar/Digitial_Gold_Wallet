package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.Vendor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface VendorRepository
        extends JpaRepository<Vendor, Integer> {

    boolean existsByContactEmail(String contactEmail);

    boolean existsByContactEmailIgnoreCaseAndVendorIdNot(
            String email,
            Integer vendorId
    );

    boolean existsByContactEmailIgnoreCase(String email);

    Optional<Vendor> findFirstByVendorNameIgnoreCase(
            String vendorName
    );

    // SERVER-SIDE SEARCH WITH PAGINATION

    Page<Vendor>
    findByVendorIdOrVendorNameContainingIgnoreCaseOrContactPersonNameContainingIgnoreCaseOrContactEmailContainingIgnoreCaseOrContactPhoneContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrWebsiteUrlContainingIgnoreCase(
            Integer vendorId,
            String vendorName,
            String contactPersonName,
            String contactEmail,
            String contactPhone,
            String description,
            String websiteUrl,
            Pageable pageable
    );

}