package com.digitalgoldvault.Controller;


import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("aravinth")
public class UserPayment {

    @Autowired
    private UserService userService;

    // Fetch all users

    @GetMapping("/users")
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    
}
