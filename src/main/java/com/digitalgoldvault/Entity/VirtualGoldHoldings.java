package com.digitalgoldvault.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "virtual_gold_holdings")
@NoArgsConstructor
@Getter
@Setter
public class VirtualGoldHoldings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "holding_id")
    private Integer holdingId;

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

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;



    public VirtualGoldHoldings(User user, VendorBranch vendorBranch,
                              BigDecimal quantity) {
        this.user = user;
        this.vendorBranch = vendorBranch;
        this.quantity = quantity;
    }

}

