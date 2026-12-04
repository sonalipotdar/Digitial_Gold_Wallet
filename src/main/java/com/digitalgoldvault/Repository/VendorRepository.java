package com.digitalgoldvault.Repository;
import com.digitalgoldvault.Entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
public interface VendorRepository extends JpaRepository<Vendor, Integer> {
    boolean existsByContactEmail(String contactEmail);
    boolean existsByContactEmailIgnoreCaseAndVendorIdNot(String email, Integer vendorId);
    boolean existsByContactEmailIgnoreCase(String email);
}
