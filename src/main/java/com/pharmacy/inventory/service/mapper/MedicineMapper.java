package com.pharmacy.inventory.service.mapper;

import com.pharmacy.inventory.service.dto.MedicineRequestDTO;
import com.pharmacy.inventory.service.dto.MedicineResponseDTO;
import com.pharmacy.inventory.service.entity.Medicine;
import org.springframework.stereotype.Component;

@Component
public class MedicineMapper {
    public Medicine toEntity (MedicineRequestDTO dto) {
        if(dto == null) {
            return null;
        }
        Medicine medicine = new Medicine();
        medicine.setMedicineName(dto.getMedicineName());
        medicine.setDescription(dto.getDescription());
        medicine.setCategory(dto.getCategory());
        medicine.setStock(dto.getStock());
        medicine.setMinStock(dto.getMinStock());
        medicine.setBatchNumber(dto.getBatchNumber());
        medicine.setManufacturer(dto.getManufacturer());
        medicine.setExpiryDate(dto.getExpiryDate());
        return medicine;
    }
    public MedicineResponseDTO toResponseDTO (Medicine medicine) {
        if(medicine == null) {
            return null;
        }
        MedicineResponseDTO response = new MedicineResponseDTO();
        response.setBatchNumber(medicine.getBatchNumber());
        response.setId(medicine.getId());
        response.setDescription(medicine.getDescription());
        response.setManufacturer(medicine.getManufacturer());
        response.setMedicineName(medicine.getMedicineName());
        response.setMinStock(medicine.getMinStock());
        response.setExpiryDate(medicine.getExpiryDate());
        response.setLastUpdatedAt(medicine.getLastUpdatedAt());
        response.setCreatedAt(medicine.getCreatedAt());
        response.setCategory(medicine.getCategory());
        response.setStock(medicine.getStock());
        return response;
    }

}
