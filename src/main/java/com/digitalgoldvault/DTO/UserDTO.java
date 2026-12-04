package com.digitalgoldvault.DTO;

import com.digitalgoldvault.Entity.Addresses;
import com.digitalgoldvault.Entity.User;
import java.math.BigDecimal;

public record UserDTO(Integer userId, String email, String name, BigDecimal balance,  AddressRequestDTO address) {

    public static UserDTO from(User user, Addresses address) {
        AddressRequestDTO addressDTO = new AddressRequestDTO();

        addressDTO.setStreet(address.getStreet());
        addressDTO.setCity(address.getCity());
        addressDTO.setState(address.getState());
        addressDTO.setPostalCode(address.getPostalCode());
        addressDTO.setCountry(address.getCountry());
        return new UserDTO(user.getUserId(), user.getEmail(), user.getName(), user.getBalance(),addressDTO);
    }
}