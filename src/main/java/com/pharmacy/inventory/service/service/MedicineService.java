package com.pharmacy.inventory.service.service;

import com.pharmacy.inventory.service.dto.MedicineRequestDTO;
import com.pharmacy.inventory.service.dto.MedicineResponseDTO;
import com.pharmacy.inventory.service.entity.Medicine;
import com.pharmacy.inventory.service.exception.DuplicateResourceException;
import com.pharmacy.inventory.service.exception.ResourceNotFoundException;
import com.pharmacy.inventory.service.mapper.MedicineMapper;
import com.pharmacy.inventory.service.repository.MedicineRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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
            throw new DuplicateResourceException(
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
        Medicine medicine = medicineRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(()->new ResourceNotFoundException(
                "Medicine not found with id " +id + "."
        ));
        medicine.setDeleted(true);
        medicine.setDeletedAt(LocalDateTime.now());
        medicineRepository.save(medicine);
    }
    public List<MedicineResponseDTO> getAll() {
       List<Medicine> medicines = medicineRepository.findByDeletedFalse();

       // Convert each active Medicine entity to a MedicineResponseDTO and collect into a list
       return medicines.stream()
               .map(medicineMapper::toResponseDTO)
               .toList();
    }

    public MedicineResponseDTO getById(UUID id) {
       Medicine medicine = medicineRepository.findByIdAndDeletedFalse(id)
               .orElseThrow(()->new ResourceNotFoundException(
               "Medicine not found with id: " + id + "."
       ));
       return medicineMapper.toResponseDTO(medicine);
       }

    public List<MedicineResponseDTO> searchByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Search name must not be blank.");
        }
        List<Medicine> medicines = medicineRepository
                .findByDeletedFalseAndMedicineNameContainingIgnoreCase(name.trim());
        return medicines.stream()
                .map(medicineMapper::toResponseDTO)
                .toList();
    }

       public MedicineResponseDTO update(UUID id, MedicineRequestDTO request) {
           Medicine medicine = medicineRepository.findByIdAndDeletedFalse(id)
                   .orElseThrow(()->new ResourceNotFoundException(
                   "Medicine not found with id " +id + "."
           ));

           // ensuring that database has unique batch number of each and every medicine.
           if(!medicine.getBatchNumber().equals(request.getBatchNumber())
                   && medicineRepository.existsByBatchNumber(request.getBatchNumber()))
               throw new DuplicateResourceException( "Batch number already exists: " + request.getBatchNumber());

           // Allow stock to drop below minStock (down to 0) when selling; minStock is the low-stock alert threshold.
           // Negative stock is already rejected by @PositiveOrZero on MedicineRequestDTO.

           // set updated value to medicine by using dto_mapper
           medicine.setMedicineName(request.getMedicineName());
           medicine.setDescription(request.getDescription());
           medicine.setCategory(request.getCategory());
           medicine.setStock(request.getStock());
           medicine.setMinStock(request.getMinStock());
           medicine.setBatchNumber(request.getBatchNumber());
           medicine.setManufacturer(request.getManufacturer());
           medicine.setExpiryDate(request.getExpiryDate());

           //saving the updated value to the database
           Medicine updated = medicineRepository.save(medicine);
           return medicineMapper.toResponseDTO(updated);
       }

       @Transactional
       public MedicineResponseDTO sell(UUID id, long quantity) {
           if (quantity <= 0) {
               throw new IllegalArgumentException("Sell quantity must be greater than 0.");
           }

           Medicine medicine = medicineRepository.findByIdAndDeletedFalse(id)
                   .orElseThrow(() -> new ResourceNotFoundException(
                           "Medicine not found with id " + id + "."
                   ));

           if (quantity > medicine.getStock()) {
               throw new IllegalArgumentException(
                       "Not sufficient stock to sell. Available stock: " + medicine.getStock()
                               + ", requested quantity: " + quantity + "."
               );
           }
           medicine.setStock(medicine.getStock() - quantity);
           Medicine updated = medicineRepository.save(medicine);
           return medicineMapper.toResponseDTO(updated);
       }

}
