package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.*;
import com.digitalgoldvault.Entity.*;
import com.digitalgoldvault.Repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class VendorBranchService {

    private final VendorBranchRepository branchRepository;
    private final VendorRepository vendorRepository;
    private final AddressesRepository addressRepository;


    // 1. GET ALL BRANCHES WITH PAGINATION AND SEARCH

    @Transactional(readOnly = true)
    public Page<VendorBranchResponse> getAllBranches(
            String search, int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("branchId").ascending()
        );

        Page<VendorBranch> branches;

        if (search == null || search.isBlank()) {

            branches = branchRepository.findAll(pageable);

        } else {

            try {

                Integer branchOrAddressId =
                        Integer.valueOf(search.trim());

                Long vendorId =
                        Long.valueOf(search.trim());

                branches = branchRepository
                        .findByBranchIdOrVendor_VendorIdOrAddresses_Id(
                                branchOrAddressId,
                                vendorId,
                                branchOrAddressId,
                                pageable
                        );

            } catch (NumberFormatException e) {

                branches = Page.empty(pageable);
            }
        }

        return branches.map(this::convertToResponse);
    }


    // 2. VIEW BRANCH BY ID

    @Transactional(readOnly = true)
    public VendorBranchResponse getBranchById(Integer id) {

        VendorBranch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Branch not found"
                ));

        return convertToResponse(branch);
    }


    // 3. ADD NEW BRANCH

    @Transactional
    public VendorBranchResponse addBranch(
            VendorBranchRequest request) {

        Vendor vendor = vendorRepository
                .findById(request.getVendorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vendor not found"
                ));

        Addresses address = addressRepository
                .findById(request.getAddressId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Address not found"
                ));

        VendorBranch branch = new VendorBranch();

        branch.setVendor(vendor);
        branch.setAddress(address);
        branch.setQuantity(request.getQuantity());

        VendorBranch savedBranch =
                branchRepository.save(branch);

        return convertToResponse(savedBranch);
    }


    // 4. UPDATE EXISTING BRANCH

    @Transactional
    public VendorBranchResponse updateBranch(
            Integer id,
            VendorBranchRequest request) {

        VendorBranch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Branch not found"
                ));

        Vendor vendor = vendorRepository
                .findById(request.getVendorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vendor not found"
                ));

        Addresses address = addressRepository
                .findById(request.getAddressId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Address not found"
                ));

        branch.setVendor(vendor);
        branch.setAddress(address);
        branch.setQuantity(request.getQuantity());

        VendorBranch updatedBranch =
                branchRepository.save(branch);

        return convertToResponse(updatedBranch);
    }


    // 5. CONVERT ENTITY TO RESPONSE DTO

    private VendorBranchResponse convertToResponse(
            VendorBranch branch) {

        Vendor vendor = branch.getVendor();
        Addresses address = branch.getAddress();

        return new VendorBranchResponse(

                branch.getBranchId(),

                vendor != null ? vendor.getVendorId() : null,
                vendor != null ? vendor.getVendorName() : null,

                address != null ? address.getId() : null,
                address != null ? address.getStreet() : null,
                address != null ? address.getCity() : null,
                address != null ? address.getState() : null,
                address != null ? address.getPostalCode() : null,
                address != null ? address.getCountry() : null,

                branch.getQuantity(),
                branch.getCreatedAt()
        );
    }
}