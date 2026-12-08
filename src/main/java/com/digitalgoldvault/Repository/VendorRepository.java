package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VendorRepository extends JpaRepository<Vendor, Integer> {

    boolean existsByContactEmail(String contactEmail);

    boolean existsByContactEmailIgnoreCaseAndVendorIdNot(
            String email, Integer vendorId);

    boolean existsByContactEmailIgnoreCase(String email);

    // Find existing vendor by name
    Optional<Vendor> findFirstByVendorNameIgnoreCase(String vendorName);
}