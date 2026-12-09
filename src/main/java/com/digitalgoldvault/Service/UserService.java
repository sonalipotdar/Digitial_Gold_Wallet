package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.DTO.UserDTO;
import com.digitalgoldvault.DTO.AddressRequestDTO;
import com.digitalgoldvault.DTO.PhysicalGoldDTO;

import com.digitalgoldvault.Entity.User;
import com.digitalgoldvault.Entity.Addresses;
import com.digitalgoldvault.Entity.PhysicalGoldTransaction;

import com.digitalgoldvault.Repository.UserRepository;
import com.digitalgoldvault.Repository.AddressesRepository;
import com.digitalgoldvault.Repository.PhysicalGoldRepo;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AddressesRepository addressesRepository;
    private final PhysicalGoldRepo physicalGoldRepo;


    // ==========================================
    // FETCH ALL USERS
    // ==========================================

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {

        List<User> users = userRepository.findAll();

        Map<Integer, Addresses> addresses =
                loadAddresses(users);

        return users.stream()
                .map(user -> toResponse(
                        user,
                        addresses.get(user.getAddressId())
                ))
                .toList();
    }


    // ==========================================
    // PAGINATION WITHOUT SEARCH
    // ==========================================

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> getUsersPage(
            Pageable pageable
    ) {

        return getUsersPage("", pageable);
    }


    // ==========================================
    // PAGINATION WITH SERVER-SIDE SEARCH
    // ==========================================

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> getUsersPage(
            String search,
            Pageable pageable
    ) {

        Page<User> users;

        if (search == null || search.isBlank()) {

            users = userRepository.findAll(pageable);

        } else {

            String keyword = search.trim();

            users = userRepository
                    .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                            keyword,
                            keyword,
                            pageable
                    );
        }

        Map<Integer, Addresses> addresses =
                loadAddresses(users.getContent());

        return users.map(user -> toResponse(
                user,
                addresses.get(user.getAddressId())
        ));
    }


    // ==========================================
    // LOAD ADDRESSES FOR USERS
    // ==========================================

    private Map<Integer, Addresses> loadAddresses(
            List<User> users
    ) {

        List<Integer> addressIds = users.stream()
                .map(User::getAddressId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return addressesRepository
                .findAllById(addressIds)
                .stream()
                .collect(Collectors.toMap(
                        Addresses::getId,
                        address -> address
                ));
    }


    // ==========================================
    // CONVERT USER ENTITY INTO RESPONSE DTO
    // ==========================================

    private UserResponseDTO toResponse(
            User user,
            Addresses address
    ) {

        AddressRequestDTO addressDTO =
                address == null
                        ? null
                        : UserDTO.from(user, address).address();

        return new UserResponseDTO(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getBalance(),
                addressDTO
        );
    }


    // ==========================================
    // ADD NEW USER
    // ==========================================

    @Transactional
    public UserResponseDTO addUser(UserDTO dto) {

        // Validate user details

        validateUser(dto);

        // Create and save address

        Addresses address = buildAddress(dto.address());

        Addresses savedAddress =
                addressesRepository.save(address);

        // Create user

        User user = new User();

        user.setName(dto.name().trim());

        user.setEmail(dto.email().trim());

        user.setAddressId(savedAddress.getId());

        // Initial wallet balance

        user.setBalance(BigDecimal.ZERO);

        User savedUser = userRepository.save(user);

        return toResponse(savedUser, savedAddress);
    }


    // ==========================================
    // EDIT USER AND ADDRESS
    // ==========================================

    @Transactional
    public UserResponseDTO updateUser(
            Integer id,
            UserDTO dto
    ) {

        validateUser(dto);

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        // Update user information

        user.setName(dto.name().trim());

        user.setEmail(dto.email().trim());


        // Wallet balance is not editable.
        // Balance must be updated through
        // authorized financial transactions.


        // Fetch existing address

        Addresses existingAddress =
                user.getAddressId() == null
                        ? null
                        : addressesRepository
                        .findById(user.getAddressId())
                        .orElse(null);


        // Update address if provided

        if (dto.address() != null) {

            Addresses newAddress =
                    buildAddress(dto.address());


            // Create a new address only when changed

            if (!sameAddress(existingAddress, newAddress)) {

                existingAddress =
                        addressesRepository.save(newAddress);

                user.setAddressId(existingAddress.getId());
            }
        }


        // Save updated user

        User savedUser = userRepository.save(user);

        return toResponse(savedUser, existingAddress);
    }


    // ==========================================
    // VALIDATE USER DETAILS
    // ==========================================

    private void validateUser(UserDTO dto) {

        if (dto == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User details are required"
            );
        }

        if (dto.name() == null ||
                dto.name().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name is required"
            );
        }

        if (dto.name().trim().length() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name must not exceed 100 characters"
            );
        }

        if (dto.email() == null ||
                dto.email().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is required"
            );
        }

        if (dto.email().trim().length() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email must not exceed 100 characters"
            );
        }

        if (!dto.email().trim().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
        )) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid email address"
            );
        }
    }


    // ==========================================
    // CREATE ADDRESS ENTITY
    // ==========================================

    private Addresses buildAddress(
            AddressRequestDTO dto
    ) {

        if (dto == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Address details are required"
            );
        }

        Addresses address = new Addresses();

        address.setStreet(
                requiredAddressValue(
                        dto.getStreet(),
                        "Street",
                        255
                )
        );

        address.setCity(
                requiredAddressValue(
                        dto.getCity(),
                        "City",
                        200
                )
        );

        address.setState(
                requiredAddressValue(
                        dto.getState(),
                        "State",
                        200
                )
        );

        address.setPostalCode(
                requiredAddressValue(
                        dto.getPostalCode(),
                        "Postal code",
                        20
                )
        );

        address.setCountry(
                requiredAddressValue(
                        dto.getCountry(),
                        "Country",
                        100
                )
        );

        return address;
    }


    // ==========================================
    // VALIDATE ADDRESS FIELDS
    // ==========================================

    private String requiredAddressValue(
            String value,
            String field,
            int maxLength
    ) {

        if (value == null || value.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    field + " is required"
            );
        }

        String trimmed = value.trim();

        if (trimmed.length() > maxLength) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    field + " must not exceed "
                            + maxLength + " characters"
            );
        }

        return trimmed;
    }


    // ==========================================
    // COMPARE EXISTING AND UPDATED ADDRESS
    // ==========================================

    private boolean sameAddress(
            Addresses existing,
            Addresses updated
    ) {

        return existing != null

                && Objects.equals(
                existing.getStreet(),
                updated.getStreet()
        )

                && Objects.equals(
                existing.getCity(),
                updated.getCity()
        )

                && Objects.equals(
                existing.getState(),
                updated.getState()
        )

                && Objects.equals(
                existing.getPostalCode(),
                updated.getPostalCode()
        )

                && Objects.equals(
                existing.getCountry(),
                updated.getCountry()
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


        // Fetch physical gold transactions

        List<PhysicalGoldTransaction> transactions =
                physicalGoldRepo.findByUser_UserId(id);


        // Calculate total physical gold quantity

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


        // Return user and physical gold details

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