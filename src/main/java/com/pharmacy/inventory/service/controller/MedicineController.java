package com.pharmacy.inventory.service.controller;

import com.pharmacy.inventory.service.dto.MedicineRequestDTO;
import com.pharmacy.inventory.service.dto.MedicineResponseDTO;
import com.pharmacy.inventory.service.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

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
    @GetMapping("/search/{name}")
    public ResponseEntity<List<MedicineResponseDTO>> searchByName(@PathVariable String name) {
        List<MedicineResponseDTO> medicines = medicineService.searchByName(name);
        return ResponseEntity.status(HttpStatus.OK).body(medicines);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicineResponseDTO> getById(@PathVariable UUID id) {
        MedicineResponseDTO medicine = medicineService.getById(id);
        return ResponseEntity.status(HttpStatus.OK).body(medicine);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDelete(@PathVariable UUID id) {
        medicineService.softDeleted(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MedicineResponseDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody MedicineRequestDTO request) {
        MedicineResponseDTO updated = medicineService.update(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(updated);
    }

    @PatchMapping("/{id}/sell/{quantity}")
    public ResponseEntity<MedicineResponseDTO> sell(
            @PathVariable UUID id,
            @PathVariable long quantity) {
        MedicineResponseDTO updated = medicineService.sell(id, quantity);
        return ResponseEntity.status(HttpStatus.OK).body(updated);
    }
}
