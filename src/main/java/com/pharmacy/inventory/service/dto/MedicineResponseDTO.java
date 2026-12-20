package com.pharmacy.inventory.service.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class MedicineResponseDTO {

    private UUID id;
    private String medicineName;
    private String description;
    private String category;
    private Long stock;
    private Long minStock;
    private String batchNumber;
    private String manufacturer;
    private LocalDate expiryDate;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdatedAt;

}
