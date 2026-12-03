package com.digitalgoldvault.DTO;


import java.math.BigDecimal;


public class UserResponseDTO {

    private Long userId;
    private String username;
    private String email;
    private BigDecimal balance;


    public UserResponseDTO(Long userId, String username,
                           String email, BigDecimal balance) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.balance = balance;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
