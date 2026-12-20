package com.pharmacy.inventory.service.service;

import com.pharmacy.inventory.service.dto.MedicineRequestDTO;
import com.pharmacy.inventory.service.dto.MedicineResponseDTO;
import com.pharmacy.inventory.service.entity.Medicine;
import com.pharmacy.inventory.service.mapper.MedicineMapper;
import com.pharmacy.inventory.service.repository.MedicineRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MedicineService {
    private final MedicineRepository medicineRepository;
    private final MedicineMapper medicineMapper;

    public MedicineService(MedicineRepository medicineRepository, MedicineMapper medicineMapper) {
        this.medicineRepository = medicineRepository;
        this.medicineMapper = medicineMapper;
    }

    public MedicineResponseDTO add(MedicineRequestDTO dto) {
        if (medicineRepository.existsByBatchNumber(dto.getBatchNumber())) {
            throw new IllegalArgumentException(
                    "Medicine with batch Number " + dto.getBatchNumber() + " already exist."
            );
        }
        // Convert incoming DTO to entity (id and timestamps are still null here)
        Medicine medicine = medicineMapper.toEntity(dto);

        // Save to DB and capture the returned entity (now has generated id & timestamps)
        Medicine savedMedicine = medicineRepository.save(medicine);

        return medicineMapper.toResponseDTO(savedMedicine);
    }
    public void softDeleted(UUID id) {
        Medicine medicine = medicineRepository.findByIdAndDeletedFalse(id).orElseThrow(()->new IllegalArgumentException(
                "Medicine not found with id " +id + "."
        ));
        medicine.setDeleted(true);
        medicine.setDeletedAt(LocalDateTime.now());
        medicineRepository.save(medicine);
    }
    public List<MedicineResponseDTO> getAll() {
       List<Medicine> medicines = medicineRepository.findByDeletedFalse();
       return medicines.stream()
               .map(medicineMapper::toResponseDTO)
               .toList();

    }

}
