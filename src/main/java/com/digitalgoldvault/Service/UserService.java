package com.digitalgoldvault.Service;

import java.util.List;

import com.digitalgoldvault.DTO.UserResponseDTO;
import com.digitalgoldvault.Entity.User;
import com.digitalgoldvault.Entity.VirtualGoldHoldings;
import com.digitalgoldvault.Repository.UserRepository;
import com.digitalgoldvault.Repository.VirtualGoldRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import com.digitalgoldvault.DTO.UserDTO;
import com.digitalgoldvault.DTO.AddressRequestDTO;
import com.digitalgoldvault.Entity.Addresses;
import com.digitalgoldvault.Repository.AddressesRepository;
import org.springframework.transaction.annotation.Transactional;

import com.digitalgoldvault.DTO.VirtualGoldDTO;
import com.digitalgoldvault.DTO.PhysicalGoldDTO;
import com.digitalgoldvault.Entity.PhysicalGoldTransaction;
import com.digitalgoldvault.Repository.PhysicalGoldRepo;



@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressesRepository addressesRepository;

    @Autowired
    private VirtualGoldRepo virtualGoldRepo;

    // Fetch all users with only required fields
    public List<UserResponseDTO> getAllUsers() {

        List<User> users = userRepository.findAll();

        return users.stream()
                .map(user -> new UserResponseDTO(
                        user.getUserId(),
                        user.getName(),
                        user.getEmail(),
                        user.getBalance()
                ))
                .toList();
    }

    //pagination
    public Page<UserResponseDTO> getUsersPage(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(user -> new UserResponseDTO(
                        user.getUserId(),
                        user.getName(),
                        user.getEmail(),
                        user.getBalance()
                ));
    }


    @Transactional
    public UserResponseDTO addUser(UserDTO dto) {

        // Create and save new address
        Addresses address = new Addresses();
        address.setStreet(dto.address().getStreet());
        address.setCity(dto.address().getCity());
        address.setState(dto.address().getState());
        address.setPostalCode(dto.address().getPostalCode());
        address.setCountry(dto.address().getCountry());

        Addresses savedAddress = addressesRepository.save(address);

        // Create and save user
        User user = new User();
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setAddressId(savedAddress.getId());
        user.setBalance(BigDecimal.ZERO);

        User saved = userRepository.save(user);

        return new UserResponseDTO(
                saved.getUserId(),
                saved.getName(),
                saved.getEmail(),
                saved.getBalance()
        );
    }


    // EDIT
    public UserResponseDTO updateUser(Integer id, UserDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setName(dto.name());
        user.setEmail(dto.email());
        if (dto.balance() != null) {
            user.setBalance(dto.balance());
        }

        User saved = userRepository.save(user);
        return new UserResponseDTO(saved.getUserId(), saved.getName(),
                saved.getEmail(), saved.getBalance());
    }

//-----------

    public VirtualGoldDTO getUserDetails(Integer id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<VirtualGoldHoldings> holdings =
                virtualGoldRepo.findByUser_UserId(id);

        BigDecimal totalGold = BigDecimal.ZERO;

        for (VirtualGoldHoldings holding : holdings) {
            totalGold = totalGold.add(holding.getQuantity());
        }

        return new VirtualGoldDTO(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getBalance(),
                totalGold
        );
    }
    @Autowired
    private PhysicalGoldRepo physicalGoldRepo;

    // Physical Gold User Details
    @Transactional(readOnly = true)
    public PhysicalGoldDTO getPhysicalGoldDetails(Integer id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        BigDecimal totalGold = physicalGoldRepo.findByUser_UserId(id).stream()
                .map(PhysicalGoldTransaction::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PhysicalGoldDTO(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getBalance(),
                totalGold
        );
    }



}
