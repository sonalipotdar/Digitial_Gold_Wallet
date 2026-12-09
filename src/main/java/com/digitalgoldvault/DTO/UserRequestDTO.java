package com.digitalgoldvault.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRequestDTO {

    private String name;
    private String email;
    private Integer addressId;
    private AddressRequestDTO newAddress;


}

