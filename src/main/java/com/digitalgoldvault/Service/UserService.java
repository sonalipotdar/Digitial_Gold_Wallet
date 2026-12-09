
package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.DTO.UserDTO;

import com.digitalgoldvault.Entity.User;
import com.digitalgoldvault.Entity.Addresses;

import com.digitalgoldvault.Repository.UserRepository;
import com.digitalgoldvault.Repository.AddressesRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressesRepository addressesRepository;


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
    // PAGINATION + SEARCH
    // ==========================================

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

        return users.map(user -> new UserResponseDTO(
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

        // Create and save address

        Addresses address = new Addresses();

        address.setStreet(dto.address().getStreet());
        address.setCity(dto.address().getCity());
        address.setState(dto.address().getState());
        address.setPostalCode(dto.address().getPostalCode());
        address.setCountry(dto.address().getCountry());

        Addresses savedAddress =
                addressesRepository.save(address);


        // Create and save user

        User user = new User();

        user.setName(dto.name());
        user.setEmail(dto.email());

        user.setAddressId(savedAddress.getId());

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
    // UPDATE USER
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

}
