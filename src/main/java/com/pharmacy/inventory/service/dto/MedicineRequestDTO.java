package com.pharmacy.inventory.service.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Builder
public class MedicineRequestDTO {
    @NotBlank(message = "Medicine name is required")
    private String medicineName;

    private String description;

    @NotBlank(message = "Category is required")
    private String category;

    @NotNull(message = "Stock quantity is required")
    @PositiveOrZero(message = "Stock cannot be negative")
    private Long stock;

    @NotBlank(message = "Batch number is required")
    private String batchNumber;

    @NotBlank(message = "Manufacturer name is required")
    private String manufacturer;


    @NotNull(message = "Expiry date is required")
    @Future(message = "Expiry date must be in the future")
    private LocalDate expiryDate;
    @PositiveOrZero (message = "minimum stock can not be negative")
    private Long minStock;

    @AssertTrue(message = "Minimum stock cannot be greater than stock")
    public boolean isMinStockValid() {
        if (stock == null || minStock == null) {
            return true;
        }
        return minStock <= stock;
    }
}
