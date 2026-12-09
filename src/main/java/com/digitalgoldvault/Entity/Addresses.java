package com.digitalgoldvault.Entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="addresses")
public class Addresses {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="address_id")
    private int id;

    @Column(length = 255,nullable = false,name="street")
    private String street;

    @Column(length=200,nullable=false,name="city")
    private String city;

    @Column(length=200,nullable=false,name="state")
    private String state;

    @Column(length=20,nullable=false,name="postal_code")
    private String  postalCode;

    @Column(length=100,nullable=false,name="country")
    private String country;
}
