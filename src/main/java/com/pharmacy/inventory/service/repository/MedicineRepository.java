package com.pharmacy.inventory.service.repository;

import com.pharmacy.inventory.service.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicineRepository extends JpaRepository<Medicine, UUID> {
    // Checks if a medicine with the given batch number already exists
    boolean existsByBatchNumber(String batchNumber);

    // Fetches all active (non-deleted) medicines
    List<Medicine> findByDeletedFalse();

    // Finds an active (non-deleted) medicine by its ID
    Optional<Medicine> findByIdAndDeletedFalse(UUID id);

    // Searches active medicines by partial name match (case-insensitive)
    List<Medicine> findByDeletedFalseAndMedicineNameContainingIgnoreCase(String medicineName);

    // Fetches active medicines expiring within the given date range, sorted by earliest expiry first
    List<Medicine> findByDeletedFalseAndExpiryDateBetweenOrderByExpiryDateAsc(
            LocalDate startDate,
            LocalDate endDate
    );

    // Fetches active medicines that have already expired before the given date, sorted by earliest expiry first
    List<Medicine> findByDeletedFalseAndExpiryDateBeforeOrderByExpiryDateAsc(LocalDate date);

    // Fetches active medicines where stock is at or below minimum stock level, sorted by lowest stock first
    @Query("SELECT m FROM Medicine m WHERE m.deleted = false AND m.stock <= m.minStock ORDER BY m.stock ASC")
    List<Medicine> findLowStockMedicines();

}
