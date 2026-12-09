package com.digitalgoldvault.DTO;

import lombok.Getter;
import java.math.BigDecimal;

@Getter
public class UserResponseDTO {

    private Integer userId;
    private String username;
    private String email;
    private BigDecimal balance;
    private AddressRequestDTO address;

    public UserResponseDTO(
            Integer userId,
            String username,
            String email,
            BigDecimal balance
    ) {
        this(userId, username, email, balance, null);
    }

    public UserResponseDTO(
            Integer userId,
            String username,
            String email,
            BigDecimal balance,
            AddressRequestDTO address
    ) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.balance = balance;
        this.address = address;
    }
}