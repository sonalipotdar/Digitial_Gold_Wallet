
package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.VendorBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Repository
public interface VendorBranchRepository
        extends JpaRepository<VendorBranch, Integer> {

    Page<VendorBranch>
    findByVendor_VendorNameContainingIgnoreCaseOrAddress_CityContainingIgnoreCaseOrAddress_StateContainingIgnoreCase(
            String vendorName,
            String city,
            String state,
            Pageable pageable
    );

    // Get all branches belonging to a particular vendor
    List<VendorBranch> findByVendor_VendorId(Long vendorId);
}
