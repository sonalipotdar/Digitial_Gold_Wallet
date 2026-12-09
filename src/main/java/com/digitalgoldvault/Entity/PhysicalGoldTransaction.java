package com.digitalgoldvault.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "physical_gold_transactions")
@NoArgsConstructor
@Getter
@Setter
public class PhysicalGoldTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Integer transactionId;

    // Relationship with User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // Relationship with VendorBranch
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private VendorBranch vendorBranch;

    @Column(name = "quantity", nullable = false, precision = 18, scale = 2)
    private BigDecimal quantity;

    // Relationship with Address (delivery address)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_address_id")
    private Addresses deliveryAddress;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;


    public PhysicalGoldTransaction(User user, VendorBranch vendorBranch,
                                   BigDecimal quantity, Addresses deliveryAddress) {
        this.user = user;
        this.vendorBranch = vendorBranch;
        this.quantity = quantity;
        this.deliveryAddress = deliveryAddress;
    }

}

