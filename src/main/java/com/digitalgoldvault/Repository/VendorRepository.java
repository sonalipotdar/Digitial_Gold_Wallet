package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<Vendor, Integer> {

    boolean existsByContactEmail(String contactEmail);
}