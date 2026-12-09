
package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.PhysicalGoldDTO;
import com.digitalgoldvault.DTO.UserDTO;
import com.digitalgoldvault.DTO.UserResponseDTO;

import com.digitalgoldvault.Service.UserService;
import com.digitalgoldvault.Service.PhysicalGoldService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/kavya")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PhysicalGoldService physicalGoldService;


    // ==========================================
    // FETCH ALL USERS
    // ==========================================

    @GetMapping("/Users")
    public List<UserResponseDTO> getAllUsers() {

        return userService.getAllUsers();
    }


    // ==========================================
    // FETCH PHYSICAL GOLD DETAILS
    // ==========================================

    @GetMapping("/Users/{id}/physical-gold")
    public ResponseEntity<PhysicalGoldDTO> getPhysicalGoldDetails(
            @PathVariable Integer id
    ) {

        return ResponseEntity.ok(
                physicalGoldService.getPhysicalGoldDetails(id)
        );
    }


    // ==========================================
    // PAGINATION + SEARCH
    // ==========================================

    @GetMapping("/Users/page")
    public Page<UserResponseDTO> getUsersPage(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(required = false) String search

    ) {

        // Limit page size

        int safeSize = Math.min(
                Math.max(size, 1),
                100
        );


        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                safeSize,
                Sort.by("userId").ascending()
        );


        return userService.getUsersPage(search, pageable);
    }


    // ==========================================
    // ADD USER
    // ==========================================

    @PostMapping("/Users")
    public UserResponseDTO addUser(
            @RequestBody UserDTO dto
    ) {

        return userService.addUser(dto);
    }


    // ==========================================
    // UPDATE USER
    // ==========================================

    @PutMapping("/Users/{id}")
    public UserResponseDTO updateUser(
            @PathVariable Integer id,
            @RequestBody UserDTO dto
    ) {

        return userService.updateUser(id, dto);
    }

}
