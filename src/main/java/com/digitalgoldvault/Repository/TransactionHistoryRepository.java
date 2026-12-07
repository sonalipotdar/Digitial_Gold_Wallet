package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionHistoryRepository
        extends JpaRepository<TransactionHistory, Integer> {

    List<TransactionHistory> findByBranch_BranchIdOrderByCreatedAtDesc(
            Integer branchId
    );
}