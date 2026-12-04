package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.VendorBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface VendorBranch1Repository
        extends JpaRepository<VendorBranch, Integer> {

    Page<VendorBranch>
    findByVendor_VendorNameContainingIgnoreCaseOrAddress_CityContainingIgnoreCaseOrAddress_StateContainingIgnoreCase(
            String vendorName,
            String city,
            String state,
            Pageable pageable
    );
}