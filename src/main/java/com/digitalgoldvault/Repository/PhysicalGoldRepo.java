package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.PhysicalGoldTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PhysicalGoldRepo
        extends JpaRepository<PhysicalGoldTransaction, Integer> {

    List<PhysicalGoldTransaction> findByUser_UserId(Integer userId);

    @Query("SELECT COALESCE(SUM(t.quantity), 0) " +
            "FROM PhysicalGoldTransaction t " +
            "WHERE t.user.userId = :userId")
    BigDecimal sumQuantityByUserId(@Param("userId") Integer userId);
}