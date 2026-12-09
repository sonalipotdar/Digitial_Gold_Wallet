package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.PhysicalGoldTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhysicalGoldRepo
        extends JpaRepository<PhysicalGoldTransaction, Integer> {

    List<PhysicalGoldTransaction> findByUser_UserId(
            Integer userId
    );
}