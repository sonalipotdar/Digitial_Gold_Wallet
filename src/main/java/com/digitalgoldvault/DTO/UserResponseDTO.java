package com.digitalgoldvault.DTO;


import lombok.Getter;

import java.math.BigDecimal;


@Getter
public class UserResponseDTO {

    private Integer userId;
    private String username;
    private String email;
    private BigDecimal balance;



    public UserResponseDTO(Integer userId, String username,
                           String email, BigDecimal balance) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.balance = balance;
    }

}
