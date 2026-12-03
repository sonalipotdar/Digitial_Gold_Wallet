package com.digitalgoldvault.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.digitalgoldvault.Entity.VendorBranch;

@Repository
public interface VendorBranchRepository
        extends JpaRepository<VendorBranch, Integer> {
}
