package com.digitalgoldvault.Entity;
import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="vendor_branches")
public class VendorBranch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Integer branchId;

    //Relation with the Vendor
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="vendor_id")
    private Vendor vendor;

    //Relationship with Address
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="address_id")
    private Addresses address;

    @Column(name="quantity",
            precision = 18,
            scale = 2,
            nullable = false)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name="created_at",
            insertable = false,
            updatable = false)
    private LocalDateTime createdAt;

}
