
package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.DTO.UserDTO;
import com.digitalgoldvault.DTO.VirtualGoldDTO;
import com.digitalgoldvault.DTO.PhysicalGoldDTO;

import com.digitalgoldvault.Entity.User;
import com.digitalgoldvault.Entity.Addresses;
import com.digitalgoldvault.Entity.VirtualGoldHoldings;
import com.digitalgoldvault.Entity.PhysicalGoldTransaction;

import com.digitalgoldvault.Repository.UserRepository;
import com.digitalgoldvault.Repository.AddressesRepository;
import com.digitalgoldvault.Repository.VirtualGoldRepo;
import com.digitalgoldvault.Repository.PhysicalGoldRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressesRepository addressesRepository;

    @Autowired
    private VirtualGoldRepo virtualGoldRepo;

    @Autowired
    private PhysicalGoldRepo physicalGoldRepo;


    // ==========================================
    // FETCH ALL USERS
    // ==========================================

    public List<UserResponseDTO> getAllUsers() {

        List<User> users = userRepository.findAll();

        return users.stream()
                .map(user -> new UserResponseDTO(

                        user.getUserId(),

                        user.getName(),

                        user.getEmail(),

                        user.getBalance()

                ))
                .toList();
    }


    // ==========================================
    // PAGINATION
    // ==========================================

    public Page<UserResponseDTO> getUsersPage(
            Pageable pageable
    ) {

        return userRepository.findAll(pageable)
                .map(user -> new UserResponseDTO(

                        user.getUserId(),

                        user.getName(),

                        user.getEmail(),

                        user.getBalance()

                ));
    }


    // ==========================================
    // ADD NEW USER
    // ==========================================

    @Transactional
    public UserResponseDTO addUser(UserDTO dto) {

        // Create and save new address

        Addresses address = new Addresses();

        address.setStreet(
                dto.address().getStreet()
        );

        address.setCity(
                dto.address().getCity()
        );

        address.setState(
                dto.address().getState()
        );

        address.setPostalCode(
                dto.address().getPostalCode()
        );

        address.setCountry(
                dto.address().getCountry()
        );

        Addresses savedAddress =
                addressesRepository.save(address);

        // Create and save user

        User user = new User();

        user.setName(dto.name());

        user.setEmail(dto.email());

        user.setAddressId(
                savedAddress.getId()
        );

        user.setBalance(BigDecimal.ZERO);

        User saved = userRepository.save(user);

        return new UserResponseDTO(

                saved.getUserId(),

                saved.getName(),

                saved.getEmail(),

                saved.getBalance()

        );
    }


    // ==========================================
    // EDIT USER
    // ==========================================

    @Transactional
    public UserResponseDTO updateUser(
            Integer id,
            UserDTO dto
    ) {

        User user = userRepository.findById(id)

                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        user.setName(dto.name());

        user.setEmail(dto.email());

        if (dto.balance() != null) {

            user.setBalance(dto.balance());

        }

        User saved = userRepository.save(user);

        return new UserResponseDTO(

                saved.getUserId(),

                saved.getName(),

                saved.getEmail(),

                saved.getBalance()

        );
    }


    // ==========================================
    // SRISHTI - VIRTUAL GOLD DETAILS
    // ==========================================

    public VirtualGoldDTO getUserDetails(Integer id) {

        User user = userRepository.findById(id)

                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        List<VirtualGoldHoldings> holdings =

                virtualGoldRepo.findByUser_UserId(id);

        BigDecimal totalGold = BigDecimal.ZERO;

        for (VirtualGoldHoldings holding : holdings) {

            totalGold = totalGold.add(
                    holding.getQuantity()
            );

        }

        return new VirtualGoldDTO(

                user.getUserId(),

                user.getName(),

                user.getEmail(),

                user.getBalance(),

                totalGold

        );
    }


    // ==========================================
    // KAVYA - PHYSICAL GOLD TRANSACTIONS
    // ==========================================

    @Transactional(readOnly = true)
    public PhysicalGoldDTO getPhysicalGoldDetails(
            Integer id
    ) {

        // Find selected user

        User user = userRepository.findById(id)

                .orElseThrow(() ->

                        new ResponseStatusException(

                                HttpStatus.NOT_FOUND,

                                "User not found"

                        )
                );

        // Fetch transactions using existing repository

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


        // Convert physical gold transactions into DTOs

        List<PhysicalGoldDTO.TransactionDetails> details =

                transactions.stream()

                        // Latest transaction first

                        .sorted(Comparator.comparing(

                                PhysicalGoldTransaction::getCreatedAt,

                                Comparator.nullsLast(
                                        Comparator.reverseOrder()
                                )

                        ))

                        .map(transaction -> {

                            // Fetch vendor branch

                            var branch =
                                    transaction.getVendorBranch();

                            Integer branchId = null;

                            String branchName =
                                    "Branch unavailable";

                            if (branch != null) {

                                branchId =
                                        branch.getBranchId();

                                // Fetch vendor name

                                if (branch.getVendor() != null) {

                                    branchName =
                                            branch.getVendor()
                                                    .getVendorName();

                                } else {

                                    branchName = "Vendor branch";

                                }

                                // Include branch city

                                if (
                                        branch.getAddress() != null &&
                                                branch.getAddress().getCity() != null
                                ) {

                                    branchName += " - " +

                                            branch.getAddress()
                                                    .getCity();

                                }
                            }

                            // Create transaction DTO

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


        // Return user information and physical gold history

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

    private String formatDeliveryAddress(
            Addresses address
    ) {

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
