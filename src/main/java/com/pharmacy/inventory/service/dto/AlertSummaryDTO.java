package com.pharmacy.inventory.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AlertSummaryDTO {
    private int expiringCount;
    private int expiredCount;
    private int lowStockCount;

}
