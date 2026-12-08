package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.VendorBranch;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VendorBranchViewRepository
        extends JpaRepository<VendorBranch, Integer> {

    @EntityGraph(attributePaths = {"vendor", "address"})
    List<VendorBranch> findAllByVendor_VendorId(Integer vendorId);
}