package com.digitalgoldvault.Controller;


import com.digitalgoldvault.DTO.PaymentHistoryDTO;
import com.digitalgoldvault.DTO.UserDTO;
import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.Service.UserPayments;
import com.digitalgoldvault.Service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("aravinth")
@AllArgsConstructor
public class UserPayment {
    private UserPayments UserPayments;

    private UserService userService;


    // Fetch all users

    @GetMapping("/users")
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/users/page")
    public Page<UserResponseDTO> getUsersPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("userId").ascending());
        return userService.getUsersPage(pageable);
    }

    // ADD USER
    @PostMapping("/users")
    public UserResponseDTO addUser(@RequestBody UserDTO dto) {

        return userService.addUser(dto);
    }

    // UPDATE USER

    @PutMapping("/users/{id}")
    public UserResponseDTO updateUser(
            @PathVariable Integer id,
            @RequestBody UserDTO dto) {
        return userService.updateUser(id, dto);
    }

    //  payment history endpoint

    @GetMapping("/users/{userId}/payments")
    public PaymentHistoryDTO getUserPayments(
            @PathVariable("userId") Integer userId
    ) {

        return UserPayments.getUserPayments(userId);

    }

}
