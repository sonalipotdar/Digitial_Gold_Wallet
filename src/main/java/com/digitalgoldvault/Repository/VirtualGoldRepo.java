package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.VirtualGoldHoldings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VirtualGoldRepo extends JpaRepository<VirtualGoldHoldings,Integer> {
    List<VirtualGoldHoldings> findByUser_UserId(Integer userId);
}
