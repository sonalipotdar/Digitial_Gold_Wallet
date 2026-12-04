package com.digitalgoldvault.DTO;

import com.digitalgoldvault.Entity.User;
import java.math.BigDecimal;

public record UserDTO(
        Integer userId,
        String email,
        String name,
        BigDecimal balance
) {

    public static UserDTO from(User user) {
        return new UserDTO(user.getUserId(), user.getEmail(), user.getName(), user.getBalance());
    }
}