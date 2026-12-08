package com.digitalgoldvault.Repository;
import com.digitalgoldvault.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
    boolean existsByEmailIgnoreCaseAndUserIdNot(String email, Integer userId);
    boolean existsByEmailIgnoreCase(String email);
}