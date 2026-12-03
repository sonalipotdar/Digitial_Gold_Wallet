
package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.VendorBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VendorBranchRepository
        extends JpaRepository<VendorBranch, Integer> {

    @Query("""
            SELECT branch FROM VendorBranch branch
            LEFT JOIN branch.vendor vendor
            LEFT JOIN branch.address address
            WHERE LOWER(vendor.vendorName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(address.city) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(address.state) LIKE LOWER(CONCAT('%', :search, '%'))
            """)
    Page<VendorBranch> search(
            @Param("search") String search,
            Pageable pageable);
}
