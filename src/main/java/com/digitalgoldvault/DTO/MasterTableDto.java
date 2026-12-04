package com.digitalgoldvault.DTO;

import jakarta.validation.constraints.*;

import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class MasterTableDto {

    /* ==========================================================
       1. PRIVATE CONSTRUCTOR
       ========================================================== */

    private MasterTableDto() {
    }


    /* ==========================================================
       2. PAGINATION RESPONSE DTO
       ========================================================== */

    public record PageResult<T>(

            List<T> rows,
            int page,
            int size,
            long total,
            int totalPages

    ) {

        public static <T> PageResult<T> of(Page<T> p) {

            return new PageResult<>(
                    p.getContent(),
                    p.getNumber(),
                    p.getSize(),
                    p.getTotalElements(),
                    p.getTotalPages()
            );
        }
    }


    /* ==========================================================
       3. USER INPUT DTO
       ========================================================== */

    public record UserInput(

            @NotBlank
            @Size(max = 100)
            String name,

            @NotBlank
            @Email
            @Size(max = 100)
            String email,

            @Positive
            Integer addressId

    ) {
    }


    /* ==========================================================
       4. VENDOR INPUT DTO
       ========================================================== */

    public record VendorInput(

            @NotBlank
            @Size(max = 100)
            String vendorName,

            @Size(max = 16000)
            String description,

            @Size(max = 100)
            String contactPersonName,

            @Email
            @Size(max = 100)
            String contactEmail,

            @Size(max = 20)
            String contactPhone,

            @Size(max = 255)
            String websiteUrl,

            @NotNull
            @DecimalMin("0.00")
            @Digits(integer = 16, fraction = 2)
            BigDecimal totalGoldQuantity,

            @NotNull
            @DecimalMin("0.00")
            @Digits(integer = 16, fraction = 2)
            BigDecimal currentGoldPrice

    ) {
    }


    /* ==========================================================
       5. VENDOR BRANCH INPUT DTO
       ========================================================== */

    public record BranchInput(

            @NotNull
            @Positive
            Integer vendorId,

            @NotNull
            @Positive
            Integer addressId,

            @NotNull
            @DecimalMin("0.00")
            @Digits(integer = 16, fraction = 2)
            BigDecimal quantity

    ) {
    }


    /* ==========================================================
       6. VENDOR BRANCH RESPONSE DTO
       ========================================================== */

    public record BranchRow(

            Integer branchId,
            Integer vendorId,
            String vendorName,
            Integer addressId,
            String addressLabel,
            BigDecimal quantity,
            LocalDateTime createdAt

    ) {
    }


    /* ==========================================================
       7. DROPDOWN LOOKUP DTO
       ========================================================== */

    public record Option(

            int id,
            String label

    ) {
    }


    /* ==========================================================
       8. SAVE RECORD RESPONSE DTO
       ========================================================== */

    public record Saved(

            String message,
            Integer id

    ) {
    }

}