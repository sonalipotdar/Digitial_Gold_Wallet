
package com.digitalgoldvault.Repository;

import com.digitalgoldvault.Entity.Payments;
import com.digitalgoldvault.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndUserIdNot(
            String email, Integer userId
    );


}
