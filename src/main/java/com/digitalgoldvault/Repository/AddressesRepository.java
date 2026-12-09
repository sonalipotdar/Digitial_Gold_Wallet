package com.digitalgoldvault.Repository;


import com.digitalgoldvault.Entity.Addresses;
import com.digitalgoldvault.Entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressesRepository extends JpaRepository<Addresses,Integer> {
}
