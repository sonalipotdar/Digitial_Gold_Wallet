
package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.PhysicalGoldDTO;

import com.digitalgoldvault.Entity.User;
import com.digitalgoldvault.Entity.Addresses;
import com.digitalgoldvault.Entity.PhysicalGoldTransaction;

import com.digitalgoldvault.Repository.UserRepository;
import com.digitalgoldvault.Repository.PhysicalGoldRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class PhysicalGoldService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PhysicalGoldRepo physicalGoldRepo;


    // ==========================================
    // FETCH PHYSICAL GOLD DETAILS
    // ==========================================

    @Transactional(readOnly = true)
    public PhysicalGoldDTO getPhysicalGoldDetails(Integer id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );


        // Fetch physical gold transactions

        List<PhysicalGoldTransaction> transactions =
                physicalGoldRepo.findByUser_UserId(id);


        // Calculate total physical gold

        BigDecimal totalGold = transactions.stream()
                .map(PhysicalGoldTransaction::getQuantity)
                .filter(Objects::nonNull)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );


        // Convert transactions into DTOs

        List<PhysicalGoldDTO.TransactionDetails> details =
                transactions.stream()

                        .sorted(Comparator.comparing(
                                PhysicalGoldTransaction::getCreatedAt,
                                Comparator.nullsLast(
                                        Comparator.reverseOrder()
                                )
                        ))

                        .map(transaction -> {

                            var branch = transaction.getVendorBranch();

                            Integer branchId = null;

                            String branchName = "Branch unavailable";


                            if (branch != null) {

                                branchId = branch.getBranchId();

                                if (branch.getVendor() != null) {

                                    branchName = branch.getVendor()
                                            .getVendorName();

                                } else {

                                    branchName = "Vendor branch";

                                }

                                if (
                                        branch.getAddress() != null &&
                                                branch.getAddress().getCity() != null
                                ) {

                                    branchName += " - " +
                                            branch.getAddress().getCity();

                                }
                            }


                            return new PhysicalGoldDTO.TransactionDetails(

                                    transaction.getTransactionId(),

                                    branchId,

                                    branchName,

                                    transaction.getQuantity(),

                                    formatDeliveryAddress(
                                            transaction.getDeliveryAddress()
                                    ),

                                    transaction.getCreatedAt()
                            );

                        })
                        .toList();


        // Return physical gold details

        return new PhysicalGoldDTO(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getBalance(),
                totalGold,
                details
        );
    }


    // ==========================================
    // FORMAT DELIVERY ADDRESS
    // ==========================================

    private String formatDeliveryAddress(Addresses address) {

        if (address == null) {
            return "Address unavailable";
        }

        String result = Stream.of(
                        address.getStreet(),
                        address.getCity(),
                        address.getState(),
                        address.getPostalCode(),
                        address.getCountry()
                )
                .filter(Objects::nonNull)
                .filter(value -> !value.isBlank())
                .collect(Collectors.joining(", "));

        return result.isBlank()
                ? "Address unavailable"
                : result;
    }

}
