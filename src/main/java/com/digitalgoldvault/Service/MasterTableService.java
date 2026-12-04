package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.MasterTableDto.*;
import com.digitalgoldvault.Entity.*;
import com.digitalgoldvault.Repository.*;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class MasterTableService {

    /* ==========================================================
       1. REPOSITORY DEPENDENCIES
       ========================================================== */

    private final UserRepository users;
    private final VendorRepository vendors;
    private final VendorBranchRepository branches;
    private final AddressesRepository addresses;


    /* ==========================================================
       2. CONSTRUCTOR INJECTION
       ========================================================== */

    public MasterTableService(
            UserRepository users,
            VendorRepository vendors,
            VendorBranchRepository branches,
            AddressesRepository addresses
    ) {
        this.users = users;
        this.vendors = vendors;
        this.branches = branches;
        this.addresses = addresses;
    }


    /* ==========================================================
       3. PAGINATION CONFIGURATION
       ========================================================== */

    private Pageable pageable(int page, int size, String id) {

        // Validate pagination parameters

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination"
            );
        }

        // Sort records by ID in descending order

        return PageRequest.of(
                page,
                size,
                Sort.by(id).ascending()
        );
    }


    /* ==========================================================
       4. USER MASTER TABLE
       ========================================================== */

    // Retrieve users with pagination

    public PageResult<User> users(int page, int size) {

        var p = pageable(page, size, "userId");

        return PageResult.of(
                users.findAll(p)
        );
    }


    // Add or update a user

    @Transactional
    public Saved saveUser(Integer id, UserInput in) {

        // Create a new user or retrieve an existing user

        User u = id == null
                ? new User()
                : users.findById(id)
                .orElseThrow(() -> missing("User"));


        // Validate email uniqueness

        String email = in.email().trim();

        if (id == null
                ? users.existsByEmailIgnoreCase(email)
                : users.existsByEmailIgnoreCaseAndUserIdNot(email, id)) {

            throw duplicate("User email");
        }


        // Validate the linked address

        if (in.addressId() != null
                && !addresses.existsById(in.addressId())) {

            throw missing("Address");
        }


        // Set user information

        u.setName(in.name().trim());
        u.setEmail(email);
        u.setAddressId(in.addressId());


        // Initialize wallet balance for new users

        if (id == null) {
            u.setBalance(BigDecimal.ZERO);
        }


        // Save the user and return the response

        return new Saved(
                id == null
                        ? "User added successfully"
                        : "User updated successfully",

                users.saveAndFlush(u).getUserId()
        );
    }


    /* ==========================================================
       5. VENDOR MASTER TABLE
       ========================================================== */

    // Retrieve vendors with pagination

    public PageResult<Vendor> vendors(int page, int size) {

        var p = pageable(page, size, "vendorId");

        return PageResult.of(
                vendors.findAll(p)
        );
    }


    // Add or update a vendor

    @Transactional
    public Saved saveVendor(Integer id, VendorInput in) {

        // Create a new vendor or retrieve an existing vendor

        Vendor v = id == null
                ? new Vendor()
                : vendors.findById(id)
                .orElseThrow(() -> missing("Vendor"));


        // Normalize the contact email

        String email = in.contactEmail() == null
                || in.contactEmail().isBlank()
                ? null
                : in.contactEmail().trim();


        // Validate contact email uniqueness

        if (email != null &&
                (id == null
                        ? vendors.existsByContactEmailIgnoreCase(email)
                        : vendors.existsByContactEmailIgnoreCaseAndVendorIdNot(
                        email,
                        id
                ))) {

            throw duplicate("Vendor email");
        }


        // Set vendor basic information

        v.setVendorName(in.vendorName().trim());
        v.setDescription(in.description());


        // Set vendor contact information

        v.setContactPersonName(in.contactPersonName());
        v.setContactEmail(email);
        v.setContactPhone(in.contactPhone());
        v.setWebsiteUrl(in.websiteUrl());


        // Set gold inventory and price information

        v.setTotalGoldQuantity(in.totalGoldQuantity());
        v.setCurrentGoldPrice(in.currentGoldPrice());


        // Save the vendor and return the response

        return new Saved(
                id == null
                        ? "Vendor added successfully"
                        : "Vendor updated successfully",

                vendors.saveAndFlush(v).getVendorId()
        );
    }


    /* ==========================================================
       6. VENDOR BRANCH MASTER TABLE
       ========================================================== */

    // Retrieve vendor branches with pagination

    public PageResult<BranchRow> branches(
            int page,
            int size
    ) {

        var p = pageable(page, size, "branchId");

        return PageResult.of(
                branches.findAll(p)
                        .map(this::branchRow)
        );
    }


    // Add or update a vendor branch

    @Transactional
    public Saved saveBranch(Integer id, BranchInput in) {

        // Create a new branch or retrieve an existing branch

        VendorBranch b = id == null
                ? new VendorBranch()
                : branches.findById(id)
                .orElseThrow(() -> missing("Vendor branch"));


        // Retrieve and assign the linked vendor

        b.setVendor(
                vendors.findById(in.vendorId())
                        .orElseThrow(() -> missing("Vendor"))
        );


        // Retrieve and assign the linked address

        b.setAddress(
                addresses.findById(in.addressId())
                        .orElseThrow(() -> missing("Address"))
        );


        // Set branch gold quantity

        b.setQuantity(in.quantity());


        // Save the branch and return the response

        return new Saved(
                id == null
                        ? "Branch added successfully"
                        : "Branch updated successfully",

                branches.saveAndFlush(b).getBranchId()
        );
    }


    /* ==========================================================
       7. ENTITY TO DTO CONVERSION
       ========================================================== */

    // Convert address fields into a readable address label

    private String addressLabel(Addresses a) {

        return a.getStreet() + ", "
                + a.getCity() + ", "
                + a.getState() + " "
                + a.getPostalCode() + ", "
                + a.getCountry();
    }


    // Convert VendorBranch entity into BranchRow DTO

    private BranchRow branchRow(VendorBranch b) {

        var v = b.getVendor();
        var a = b.getAddress();

        return new BranchRow(

                b.getBranchId(),

                v == null ? null : v.getVendorId(),

                v == null ? null : v.getVendorName(),

                a == null ? null : a.getId(),

                a == null ? null : addressLabel(a),

                b.getQuantity(),

                b.getCreatedAt()
        );
    }


    /* ==========================================================
       8. DROPDOWN LOOKUP METHODS
       ========================================================== */

    // Retrieve all addresses for the address dropdown

    public List<Option> addressOptions() {

        return addresses.findAll(Sort.by("id"))
                .stream()
                .map(a -> new Option(
                        a.getId(),
                        addressLabel(a)
                ))
                .toList();
    }


    // Retrieve all vendors for the vendor dropdown

    public List<Option> vendorOptions() {

        return vendors.findAll(Sort.by("vendorId"))
                .stream()
                .map(v -> new Option(
                        v.getVendorId(),
                        v.getVendorName()
                ))
                .toList();
    }


    /* ==========================================================
       9. EXCEPTION HELPER METHODS
       ========================================================== */

    // Generate a 404 Not Found exception

    private ResponseStatusException missing(String name) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                name + " not found"
        );
    }


    // Generate a 409 Conflict exception

    private ResponseStatusException duplicate(String name) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                name + " already exists"
        );
    }

}
