package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.VirtualGoldDTO;
import com.digitalgoldvault.Entity.User;
import com.digitalgoldvault.Entity.VirtualGoldHoldings;
import com.digitalgoldvault.Repository.UserRepository;
import com.digitalgoldvault.Repository.VirtualGoldRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class VirtualGoldService {
    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final VirtualGoldRepo virtualGoldRepo;

    public VirtualGoldService(UserRepository userRepository, VirtualGoldRepo virtualGoldRepo) {
        this.userRepository = userRepository;
        this.virtualGoldRepo = virtualGoldRepo;
    }

    // ==========================================
    // SRISHTI - VIRTUAL GOLD DETAILS
    // ==========================================

    public VirtualGoldDTO getUserDetails(Integer id) {

        User user = userRepository.findById(id)

                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        List<VirtualGoldHoldings> holdings =

                virtualGoldRepo.findByUser_UserId(id);

        BigDecimal totalGold = BigDecimal.ZERO;

        for (VirtualGoldHoldings holding : holdings) {

            totalGold = totalGold.add(
                    holding.getQuantity()
            );

        }

        return new VirtualGoldDTO(

                user.getUserId(),

                user.getName(),

                user.getEmail(),

                user.getBalance(),

                totalGold

        );
    }

}
