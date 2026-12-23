package com.pharmacy.inventory.service.service;

import com.pharmacy.inventory.service.dto.AlertSummaryDTO;
import com.pharmacy.inventory.service.dto.MedicineResponseDTO;
import com.pharmacy.inventory.service.entity.Medicine;
import com.pharmacy.inventory.service.mapper.MedicineMapper;
import com.pharmacy.inventory.service.repository.MedicineRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AlertService {
    private final MedicineMapper medicineMapper;
    private final MedicineRepository medicineRepository;
    public AlertService(MedicineRepository medicineRepository, MedicineMapper medicineMapper) {
        this.medicineRepository = medicineRepository;
        this.medicineMapper = medicineMapper;
    }
    public List<MedicineResponseDTO> getExpiringMedicines(int days){
        if(days <=0 ) {
            throw new IllegalArgumentException("Days must be greater than 0.");
        }
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(days); // calculating endDate by adding specified days to today(ex: 180 days)

        List<Medicine> medicines = medicineRepository
                .findByDeletedFalseAndExpiryDateBetweenOrderByExpiryDateAsc(today,endDate);
        // Convert each expiring Medicine entity to a MedicineResponseDTO
        return medicines.stream()
                .map(medicineMapper :: toResponseDTO)
                .toList();
    }
    public List<MedicineResponseDTO> getExpiredMedicines(){
        LocalDate today = LocalDate.now();
        List<Medicine> medicines = medicineRepository.findByDeletedFalseAndExpiryDateBeforeOrderByExpiryDateAsc(today);
        return medicines.stream()
                .map(medicineMapper :: toResponseDTO)
                .toList();
    }

    public List<MedicineResponseDTO> getLowStockMedicines () {
        List<Medicine> medicines = medicineRepository.findLowStockMedicines();
        return medicines.stream()
                .map(medicineMapper :: toResponseDTO)
                .toList();
    }
    public AlertSummaryDTO getAlertSummary(int days) {
        int expiringCount = getExpiringMedicines(days).size();
        int expiredCount = getExpiredMedicines().size();
        int lowStockCount = getLowStockMedicines().size();
        return new AlertSummaryDTO(expiringCount,expiredCount,lowStockCount);

    }



}
