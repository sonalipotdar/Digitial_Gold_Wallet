
package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.VendorBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VendorBranchRepository
        extends JpaRepository<VendorBranch, Integer> {

}
