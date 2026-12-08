package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.*;
import com.digitalgoldvault.Entity.*;
import com.digitalgoldvault.Repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class VendorBranchService {

    private final VendorBranchRepository vendorBranchRepository;
    private final VendorRepository vendorRepository;
    private final AddressesRepository addressesRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;

    public VendorBranchService(
            VendorBranchRepository vendorBranchRepository,
            VendorRepository vendorRepository,
            AddressesRepository addressesRepository,
            TransactionHistoryRepository transactionHistoryRepository) {

        this.vendorBranchRepository = vendorBranchRepository;
        this.vendorRepository = vendorRepository;
        this.addressesRepository = addressesRepository;
        this.transactionHistoryRepository = transactionHistoryRepository;
    }

    // Add a new vendor branch
    @Transactional
    public VendorBranchResponse addVendorBranch(VendorBranchRequest request) {

        // Find existing vendor or create a new one
        Vendor vendor = findOrCreateVendor(request.getVendorName());

        // Create and save new address
        Addresses address = createAddress(request);

        // Create vendor branch
        VendorBranch branch = new VendorBranch();

        branch.setVendor(vendor);
        branch.setAddress(address);
        branch.setQuantity(request.getQuantity());

        VendorBranch savedBranch = vendorBranchRepository.save(branch);

        return toBranchResponse(savedBranch);
    }

    // Get all vendor branches with search and pagination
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

    // View one branch with its transaction history
    @Transactional(readOnly = true)
    public VendorBranchDetailResponse getBranchDetails(Integer id) {

        VendorBranch branch = vendorBranchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vendor branch not found"
                ));

        // Find transactions using branch ID
        List<TransactionHistoryResponse> transactions =
                transactionHistoryRepository
                        .findByBranch_BranchIdOrderByCreatedAtDesc(id)
                        .stream()
                        .map(this::toTransactionResponse)
                        .toList();

        return new VendorBranchDetailResponse(
                toBranchResponse(branch),
                transactions
        );
    }

    // Edit an existing vendor branch
    @Transactional
    public VendorBranchResponse updateVendorBranch(
            Integer id, VendorBranchRequest request) {

        VendorBranch branch = vendorBranchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vendor branch not found"
                ));

        // Find existing vendor or create a new one
        Vendor vendor = findOrCreateVendor(request.getVendorName());

        // Save the updated address
        Addresses address = createAddress(request);

        branch.setVendor(vendor);
        branch.setAddress(address);
        branch.setQuantity(request.getQuantity());

        VendorBranch updatedBranch = vendorBranchRepository.save(branch);

        return toBranchResponse(updatedBranch);
    }

    // Find existing vendor or create new vendor
    private Vendor findOrCreateVendor(String vendorName) {

        return vendorRepository
                .findFirstByVendorNameIgnoreCase(vendorName.trim())
                .orElseGet(() -> {

                    Vendor newVendor = new Vendor();

                    newVendor.setVendorName(vendorName.trim());
                    newVendor.setTotalGoldQuantity(BigDecimal.ZERO);
                    newVendor.setCurrentGoldPrice(
                            new BigDecimal("5700.00")
                    );

                    return vendorRepository.save(newVendor);
                });
    }

    // Create and save address
    private Addresses createAddress(VendorBranchRequest request) {

        Addresses address = new Addresses();

        address.setStreet(request.getStreet().trim());
        address.setCity(request.getCity().trim());
        address.setState(request.getState().trim());
        address.setPostalCode(request.getPostalCode().trim());
        address.setCountry(request.getCountry().trim());

        return addressesRepository.save(address);
    }

    // Convert branch entity into response DTO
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

    // Convert transaction entity into response DTO
    private TransactionHistoryResponse toTransactionResponse(
            TransactionHistory transaction) {

        return new TransactionHistoryResponse(
                transaction.getTransactionId(),

                transaction.getUser() != null
                        ? transaction.getUser().getUserId()
                        : null,

                transaction.getTransactionType(),
                transaction.getTransactionStatus(),
                transaction.getQuantity(),
                transaction.getAmount(),
                transaction.getCreatedAt()
        );
    }
    @Transactional(readOnly = true)
    public List<VendorBranchResponse> getBranchesByVendor(
            Integer vendorId
    ) {

        return vendorBranchRepository
                .findByVendor_VendorId(vendorId)
                .stream()
                .map(this::toBranchResponse)
                .toList();
    }
}