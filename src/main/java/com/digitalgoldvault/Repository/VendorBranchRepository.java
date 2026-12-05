package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.VendorBranch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VendorBranchRepository
        extends JpaRepository<VendorBranch, Integer> {

    Page<VendorBranch> findByBranchIdOrVendor_VendorIdOrAddress_Id(
            Integer branchId,
            Integer vendorId,
            Integer addressId,
            Pageable pageable
    );
}