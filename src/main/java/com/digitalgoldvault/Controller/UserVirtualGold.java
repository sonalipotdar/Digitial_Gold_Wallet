package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.UserDTO;
import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import com.digitalgoldvault.Service.VirtualGoldService;

import com.digitalgoldvault.DTO.VirtualGoldDTO;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
@RequestMapping("/srishti")
public class UserVirtualGold {

    @Autowired
    private UserService userService;

    @Autowired
    private VirtualGoldService virtualGoldService;


    @GetMapping("/users")
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    // Paginated users
    @GetMapping("/users/page")
    public Page<UserResponseDTO> getUsersPage(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(name = "search", defaultValue = "")
            String search
    ) {

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by("userId").ascending()
        );

        return userService.getUsersPage(
                search,
                pageable
        );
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


    //Virtual Gold Details for a specific user
    @GetMapping("/users/{id}")
    public VirtualGoldDTO getUserDetails(@PathVariable Integer id) {
        return virtualGoldService.getUserDetails(id);
    }

}
