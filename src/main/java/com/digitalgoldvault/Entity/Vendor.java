
package com.digitalgoldvault.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vendors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vendor_id")
    private Integer vendorId;

    @Column(name = "vendor_name", length = 100)
    private String vendorName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "contact_person_name", length = 100)
    private String contactPersonName;

    @Column(name = "contact_email", length = 100)
    private String contactEmail;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "website_url", length = 255)
    private String websiteUrl;

    @Column(name = "total_gold_quantity", precision = 18, scale = 2)
    private BigDecimal totalGoldQuantity;

    @Column(name = "current_gold_price", precision = 18, scale = 2)
    private BigDecimal currentGoldPrice;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (totalGoldQuantity == null) {
            totalGoldQuantity = BigDecimal.ZERO;
        }
    }
}
