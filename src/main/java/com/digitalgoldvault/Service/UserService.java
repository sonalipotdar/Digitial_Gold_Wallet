package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.DTO.AddressRequestDTO;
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
import java.util.Map;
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
    // PAGINATION
    // ==========================================

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> getUsersPage(Pageable pageable) {

        return getUsersPage("", pageable);
    }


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
    // FETCH USER ADDRESSES
    // ==========================================

    private Map<Integer, Addresses> loadAddresses(
            List<User> users
    ) {

        List<Integer> ids = users.stream()
                .map(User::getAddressId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return addressesRepository.findAllById(ids)
                .stream()
                .collect(Collectors.toMap(
                        Addresses::getId,
                        address -> address
                ));
    }


    // ==========================================
    // CONVERT USER TO RESPONSE DTO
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

        Addresses savedAddress =
                addressesRepository.save(
                        buildAddress(dto.address())
                );

        User user = new User();

        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setAddressId(savedAddress.getId());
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

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        // Update user details

        user.setName(dto.name());
        user.setEmail(dto.email());

        if (dto.balance() != null) {
            user.setBalance(dto.balance());
        }

        // Fetch existing address

        Addresses address =
                user.getAddressId() == null
                        ? null
                        : addressesRepository
                        .findById(user.getAddressId())
                        .orElse(null);

        // Update address if provided

        if (dto.address() != null) {

            Addresses requested =
                    buildAddress(dto.address());

            // Create a new address only when changed.
            // Preserve historical delivery addresses.

            if (!sameAddress(address, requested)) {

                address = addressesRepository.save(
                        requested
                );

                user.setAddressId(address.getId());
            }
        }

        User updatedUser = userRepository.save(user);

        return toResponse(updatedUser, address);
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
                        dto.getStreet(), "Street", 255
                )
        );

        address.setCity(
                requiredAddressValue(
                        dto.getCity(), "City", 200
                )
        );

        address.setState(
                requiredAddressValue(
                        dto.getState(), "State", 200
                )
        );

        address.setPostalCode(
                requiredAddressValue(
                        dto.getPostalCode(), "Postal code", 20
                )
        );

        address.setCountry(
                requiredAddressValue(
                        dto.getCountry(), "Country", 100
                )
        );

        return address;
    }


    // ==========================================
    // VALIDATE ADDRESS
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
    // COMPARE OLD AND NEW ADDRESS
    // ==========================================

    private boolean sameAddress(
            Addresses existing,
            Addresses requested
    ) {

        return existing != null

                && Objects.equals(
                existing.getStreet(),
                requested.getStreet()
        )

                && Objects.equals(
                existing.getCity(),
                requested.getCity()
        )

                && Objects.equals(
                existing.getState(),
                requested.getState()
        )

                && Objects.equals(
                existing.getPostalCode(),
                requested.getPostalCode()
        )

                && Objects.equals(
                existing.getCountry(),
                requested.getCountry()
        );
    }


    // ==========================================
    // SRISHTI - VIRTUAL GOLD DETAILS
    // ==========================================

    public VirtualGoldDTO getUserDetails(
            Integer id
    ) {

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

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        List<PhysicalGoldTransaction> transactions =
                physicalGoldRepo.findByUser_UserId(id);

        BigDecimal totalGold = transactions.stream()
                .map(PhysicalGoldTransaction::getQuantity)
                .filter(Objects::nonNull)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        List<PhysicalGoldDTO.TransactionDetails> details =
                transactions.stream()

                        .sorted(Comparator.comparing(
                                PhysicalGoldTransaction::getCreatedAt,
                                Comparator.nullsLast(
                                        Comparator.reverseOrder()
                                )
                        ))

                        .map(transaction -> {

                            var branch =
                                    transaction.getVendorBranch();

                            Integer branchId = null;

                            String branchName =
                                    "Branch unavailable";

                            if (branch != null) {

                                branchId =
                                        branch.getBranchId();

                                if (branch.getVendor() != null) {

                                    branchName =
                                            branch.getVendor()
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