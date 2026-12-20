package com.pharmacy.inventory.service.controller;

import com.pharmacy.inventory.service.dto.MedicineRequestDTO;
import com.pharmacy.inventory.service.dto.MedicineResponseDTO;
import com.pharmacy.inventory.service.entity.Medicine;
import com.pharmacy.inventory.service.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.w3c.dom.html.HTMLTableCaptionElement;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {
    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @PostMapping()
    public ResponseEntity<MedicineResponseDTO> create(@Valid @RequestBody MedicineRequestDTO requestDTO) {
        MedicineResponseDTO saved = medicineService.add(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    @GetMapping()
    public ResponseEntity<List<MedicineResponseDTO>> getAll() {
        List<MedicineResponseDTO> medicines = medicineService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(medicines);
    }
}
