package com.digitalgoldvault.Service;

import java.util.List;

import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.Entity.User;
import com.digitalgoldvault.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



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


}
