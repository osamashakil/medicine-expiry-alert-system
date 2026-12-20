package com.pharmacy.inventory.service.repository;

import com.pharmacy.inventory.service.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicineRepository extends JpaRepository<Medicine, UUID> {
    public boolean existsByBatchNumber(String batchNumber);
    List<Medicine> findByDeletedFalse();
    Optional<Medicine> findByIdAndDeletedFalse(UUID id);
}
