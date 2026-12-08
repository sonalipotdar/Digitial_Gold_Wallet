
package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.*;
import com.digitalgoldvault.Entity.*;
import com.digitalgoldvault.Repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VendorBranchService {

    private final VendorBranchRepository vendorBranchRepository;
    private final VendorRepository vendorRepository;
    private final AddressesRepository addressesRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;

    // Add new vendor branch
    @Transactional
    public VendorBranchResponse addVendorBranch(VendorBranchRequest request) {

        Vendor vendor = findOrCreateVendor(request.getVendorName());
        Addresses address = createAddress(request);

        VendorBranch branch = new VendorBranch();
        branch.setVendor(vendor);
        branch.setAddress(address);
        branch.setQuantity(request.getQuantity());

        return toBranchResponse(vendorBranchRepository.save(branch));
    }

    // Get all branches with pagination and search
    @Transactional(readOnly = true)
    public Page<VendorBranchResponse> getAllVendorBranches(
            String search, Pageable pageable) {

        Page<VendorBranch> branches;

        if (search == null || search.trim().isEmpty()) {
            branches = vendorBranchRepository.findAll(pageable);
        } else {
            String value = search.trim();

            branches = vendorBranchRepository
                    .findByVendor_VendorNameContainingIgnoreCaseOrAddress_CityContainingIgnoreCaseOrAddress_StateContainingIgnoreCase(
                            value, value, value, pageable);
        }

        return branches.map(this::toBranchResponse);
    }

    // View branch with transaction history
    @Transactional(readOnly = true)
    public VendorBranchDetailResponse getBranchDetails(Integer id) {

        VendorBranch branch = vendorBranchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vendor branch not found"));

        List<TransactionHistoryResponse> transactions =
                transactionHistoryRepository
                        .findByBranch_BranchIdOrderByCreatedAtDesc(id)
                        .stream()
                        .map(this::toTransactionResponse)
                        .toList();

        return new VendorBranchDetailResponse(
                toBranchResponse(branch), transactions);
    }

    // Update existing branch
    @Transactional
    public VendorBranchResponse updateVendorBranch(
            Integer id, VendorBranchRequest request) {

        VendorBranch branch = vendorBranchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vendor branch not found"));

        branch.setVendor(findOrCreateVendor(request.getVendorName()));
        branch.setAddress(createAddress(request));
        branch.setQuantity(request.getQuantity());

        return toBranchResponse(vendorBranchRepository.save(branch));
    }

    // Find existing vendor or create new vendor
    private Vendor findOrCreateVendor(String vendorName) {

        Vendor vendor = vendorRepository
                .findFirstByVendorNameIgnoreCase(vendorName.trim())
                .orElse(null);

        if (vendor == null) {
            vendor = new Vendor();
            vendor.setVendorName(vendorName.trim());
            vendor.setTotalGoldQuantity(BigDecimal.ZERO);
            vendor.setCurrentGoldPrice(new BigDecimal("5700.00"));

            vendor = vendorRepository.save(vendor);
        }

        return vendor;
    }

    // Create address
    private Addresses createAddress(VendorBranchRequest request) {

        Addresses address = new Addresses();

        address.setStreet(request.getStreet().trim());
        address.setCity(request.getCity().trim());
        address.setState(request.getState().trim());
        address.setPostalCode(request.getPostalCode().trim());
        address.setCountry(request.getCountry().trim());

        return addressesRepository.save(address);
    }

    // Convert branch entity into response
    private VendorBranchResponse toBranchResponse(VendorBranch branch) {

        Vendor vendor = branch.getVendor();
        Addresses address = branch.getAddress();

        return new VendorBranchResponse(
                branch.getBranchId(),
                vendor != null ? vendor.getVendorName() : null,
                address != null ? address.getStreet() : null,
                address != null ? address.getCity() : null,
                address != null ? address.getState() : null,
                address != null ? address.getPostalCode() : null,
                address != null ? address.getCountry() : null,
                branch.getQuantity(),
                branch.getCreatedAt()
        );
    }

    // Convert transaction into response
    private TransactionHistoryResponse toTransactionResponse(
            TransactionHistory transaction) {

        return new TransactionHistoryResponse(
                transaction.getTransactionId(),
                transaction.getUser() != null
                        ? transaction.getUser().getUserId() : null,
                transaction.getTransactionType(),
                transaction.getTransactionStatus(),
                transaction.getQuantity(),
                transaction.getAmount(),
                transaction.getCreatedAt()
        );
    }
}
