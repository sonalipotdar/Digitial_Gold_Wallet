package com.digitalgoldvault.Controller;

import com.digitalgoldvault.DTO.MasterTableDto.*;
import com.digitalgoldvault.Service.MasterTableService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MasterTableController {

    /* ==========================================================
       1. SERVICE DEPENDENCY & CONSTRUCTOR INJECTION
       ========================================================== */

    private final MasterTableService service;

    public MasterTableController(MasterTableService service) {
        this.service = service;
    }


    /* ==========================================================
       2. USER MASTER TABLE
       ========================================================== */

    // Get all users with pagination

    @GetMapping("/modules/users")
    public PageResult<?> users(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        return service.users(page, size);
    }


    // Add a new user

    @PostMapping("/modules/users")
    @ResponseStatus(HttpStatus.CREATED)
    public Saved addUser(
            @Valid @RequestBody UserInput in
    ) {
        return service.saveUser(null, in);
    }


    // Update an existing user

    @PutMapping("/modules/users/{id}")
    public Saved editUser(
            @PathVariable("id") Integer id,
            @Valid @RequestBody UserInput in
    ) {
        return service.saveUser(id, in);
    }


    /* ==========================================================
       3. VENDOR MASTER TABLE
       ========================================================== */

    // Get all vendors with pagination

    @GetMapping("/modules/vendors")
    public PageResult<?> vendors(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        return service.vendors(page, size);
    }


    // Add a new vendor

    @PostMapping("/modules/vendors")
    @ResponseStatus(HttpStatus.CREATED)
    public Saved addVendor(
            @Valid @RequestBody VendorInput in
    ) {
        return service.saveVendor(null, in);
    }


    // Update an existing vendor

    @PutMapping("/modules/vendors/{id}")
    public Saved editVendor(
            @PathVariable("id") Integer id,
            @Valid @RequestBody VendorInput in
    ) {
        return service.saveVendor(id, in);
    }


    /* ==========================================================
       4. VENDOR BRANCH MASTER TABLE
       ========================================================== */

    // Get all vendor branches with pagination

    @GetMapping("/modules/branches")
    public PageResult<?> branches(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        return service.branches(page, size);
    }


    // Add a new vendor branch

    @PostMapping("/modules/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Saved addBranch(
            @Valid @RequestBody BranchInput in
    ) {
        return service.saveBranch(null, in);
    }


    // Update an existing vendor branch

    @PutMapping("/modules/branches/{id}")
    public Saved editBranch(
            @PathVariable("id") Integer id,
            @Valid @RequestBody BranchInput in
    ) {
        return service.saveBranch(id, in);
    }


    /* ==========================================================
       5. LOOKUP ENDPOINTS
       ========================================================== */

    // Get address options for dropdown fields

    @GetMapping("/lookups/addresses")
    public List<Option> addresses() {
        return service.addressOptions();
    }


    // Get vendor options for dropdown fields

    @GetMapping("/lookups/vendors")
    public List<Option> vendorOptions() {
        return service.vendorOptions();
    }

}
