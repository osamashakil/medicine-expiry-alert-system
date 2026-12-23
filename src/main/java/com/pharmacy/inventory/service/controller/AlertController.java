package com.pharmacy.inventory.service.controller;

import com.pharmacy.inventory.service.dto.AlertSummaryDTO;
import com.pharmacy.inventory.service.dto.MedicineResponseDTO;
import com.pharmacy.inventory.service.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final AlertService alertService;
    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }
    @GetMapping("/expiring")
    public ResponseEntity<List<MedicineResponseDTO>> getExpiringMedicines(
            @RequestParam (defaultValue = "180") int days) {
        return ResponseEntity.ok(alertService.getExpiringMedicines(days));
    }
    @GetMapping("/expired")
    public ResponseEntity<List<MedicineResponseDTO>> getExpiredMedicines() {
        return ResponseEntity.ok(alertService.getExpiredMedicines()); // or getExpiredMedicine()
    }
    @GetMapping("/low-stock")
    public ResponseEntity<List<MedicineResponseDTO>> getLowStockMedicines() {
        return ResponseEntity.ok(alertService.getLowStockMedicines());
    }
    @GetMapping("/summary")
    public ResponseEntity<AlertSummaryDTO> getAlertSummary(@RequestParam(defaultValue = "180" ) int days ) {
        return ResponseEntity.ok(alertService.getAlertSummary(days));
    }
}

