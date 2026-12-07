package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.UserDTO;
import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.digitalgoldvault.DTO.PhysicalGoldDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/kavya")
public class UserController {

    @Autowired
    private UserService userService;

    // Fetch all users
    @GetMapping("/Users")
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/Users/{id}")
    public ResponseEntity<PhysicalGoldDTO> getPhysicalGoldDetails(@PathVariable Integer id) {
        return ResponseEntity.ok(userService.getPhysicalGoldDetails(id));
    }
    // Paginated users
    @GetMapping("/Users/page")
    public Page<UserResponseDTO> getUsersPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("userId").ascending());
        return userService.getUsersPage(pageable);
    }

    // ADD user
    @PostMapping("/Users")
    public UserResponseDTO addUser(@RequestBody UserDTO dto) {
        return userService.addUser(dto);
    }

    // EDIT user
    @PutMapping("/Users/{id}")
    public UserResponseDTO updateUser(@PathVariable Integer id, @RequestBody UserDTO dto) {
        return userService.updateUser(id, dto);
    }

    // DELETE user - record is NOT deleted, only a message is returned
    @DeleteMapping("/Users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "You can't delete this record"));
    }
}