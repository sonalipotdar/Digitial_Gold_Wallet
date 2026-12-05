
package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.Payments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentsRepository extends JpaRepository<Payments, Integer> {

    List<Payments> findByUser_UserIdOrderByCreatedAtDesc(
            Integer userId
    );
}
