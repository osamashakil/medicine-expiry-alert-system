package com.pharmacy.inventory.service.scheduler;

import com.pharmacy.inventory.service.entity.Medicine;
import com.pharmacy.inventory.service.repository.MedicineRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cglib.core.Local;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component @Slf4j
public class AlertScheduler {
    private final MedicineRepository medicineRepository;
    public AlertScheduler(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

//     Runs every day at 9:00 AM IST
    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Kolkata")
//    @Scheduled(fixedDelay = 10000)
    public void runDailyInventoryAlerts() {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(180);

        List<Medicine> expired = medicineRepository.findByDeletedFalseAndExpiryDateBeforeOrderByExpiryDateAsc(today);

        List<Medicine> expiringSoon = medicineRepository.findByDeletedFalseAndExpiryDateBetweenOrderByExpiryDateAsc(today, threshold);

        List<Medicine> lowStock = medicineRepository.findLowStockMedicines();
        log.info("=== Daily Pharmacy Alert Summary ({}) ===", today);
        log.info("Expired medicines: {}", expired.size());
        log.info("Expiring within 180 days: {}", expiringSoon.size());
        log.info("Low stock medicines: {}", lowStock.size());
    }

}
