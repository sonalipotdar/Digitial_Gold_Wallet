package com.digitalgoldvault.Service;

import java.util.List;

import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.Entity.User;
import com.digitalgoldvault.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.digitalgoldvault.DTO.UserDTO;
import java.math.BigDecimal;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Fetch all users with only required fields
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
    //pagination
    public Page<UserResponseDTO> getUsersPage(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(user -> new UserResponseDTO(
                        user.getUserId(),
                        user.getName(),
                        user.getEmail(),
                        user.getBalance()
                ));
    }

    // ADD
    public UserResponseDTO addUser(UserDTO dto) {
        User user = new User();
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setBalance(dto.balance() != null ? dto.balance() : BigDecimal.ZERO);

        User saved = userRepository.save(user);
        return new UserResponseDTO(saved.getUserId(), saved.getName(),
                saved.getEmail(), saved.getBalance());
    }

    // EDIT
    public UserResponseDTO updateUser(Integer id, UserDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setName(dto.name());
        user.setEmail(dto.email());
        if (dto.balance() != null) {
            user.setBalance(dto.balance());
        }

        User saved = userRepository.save(user);
        return new UserResponseDTO(saved.getUserId(), saved.getName(),
                saved.getEmail(), saved.getBalance());
    }

}
