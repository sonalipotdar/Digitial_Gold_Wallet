package com.digitalgoldvault.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class VendorResponseDTO {

    private String description;
    private String contactPersonName;
    private String contactEmail;
    private String contactPhone;
    private String websiteUrl;
    private BigDecimal totalGoldQuantity;
    private BigDecimal currentGoldPrice;
    private LocalDateTime createdAt;

    public VendorResponseDTO() {
    }

    public VendorResponseDTO(
            String description,
            String contactPersonName,
            String contactEmail,
            String contactPhone,
            String websiteUrl,
            BigDecimal totalGoldQuantity,
            BigDecimal currentGoldPrice,
            LocalDateTime createdAt) {
        this.description = description;
        this.contactPersonName = contactPersonName;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.websiteUrl = websiteUrl;
        this.totalGoldQuantity = totalGoldQuantity;
        this.currentGoldPrice = currentGoldPrice;
        this.createdAt = createdAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContactPersonName() {
        return contactPersonName;
    }

    public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public BigDecimal getTotalGoldQuantity() {
        return totalGoldQuantity;
    }

    public void setTotalGoldQuantity(BigDecimal totalGoldQuantity) {
        this.totalGoldQuantity = totalGoldQuantity;
    }

    public BigDecimal getCurrentGoldPrice() {
        return currentGoldPrice;
    }

    public void setCurrentGoldPrice(BigDecimal currentGoldPrice) {
        this.currentGoldPrice = currentGoldPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}