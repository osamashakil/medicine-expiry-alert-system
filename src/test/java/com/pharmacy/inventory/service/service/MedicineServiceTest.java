package com.pharmacy.inventory.service.service;

import com.pharmacy.inventory.service.dto.MedicineRequestDTO;
import com.pharmacy.inventory.service.dto.MedicineResponseDTO;
import com.pharmacy.inventory.service.entity.Medicine;
import com.pharmacy.inventory.service.exception.ResourceNotFoundException;
import com.pharmacy.inventory.service.mapper.MedicineMapper;
import com.pharmacy.inventory.service.repository.MedicineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicineServiceTest {

    @Mock
    private MedicineRepository medicineRepository;

    private MedicineService medicineService;

    @BeforeEach
    void setUp() {
        medicineService = new MedicineService(medicineRepository, new MedicineMapper());
    }

    private Medicine sampleMedicine(UUID id, long stock, long minStock) {
        return Medicine.builder()
                .id(id)
                .medicineName("Telma 40")
                .description("Telmisartan 40mg tablet for blood pressure")
                .category("Cardiovascular")
                .stock(stock)
                .minStock(minStock)
                .batchNumber("TM-2026-078")
                .manufacturer("Glenmark Pharmaceuticals")
                .expiryDate(LocalDate.of(2027, 4, 18))
                .deleted(false)
                .build();
    }

    private MedicineRequestDTO sampleRequest(long stock, long minStock) {
        return MedicineRequestDTO.builder()
                .medicineName("Telma 40")
                .description("Telmisartan 40mg tablet for blood pressure")
                .category("Cardiovascular")
                .stock(stock)
                .minStock(minStock)
                .batchNumber("TM-2026-078")
                .manufacturer("Glenmark Pharmaceuticals")
                .expiryDate(LocalDate.of(2027, 4, 18))
                .build();
    }

    @Test
    void updateAllowsStockBelowMinStockDownToZero() {
        UUID id = UUID.randomUUID();
        Medicine existing = sampleMedicine(id, 15, 10);
        when(medicineRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.of(existing));
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));

        MedicineResponseDTO afterPartialDrop = medicineService.update(id, sampleRequest(5, 10));
        assertEquals(5L, afterPartialDrop.getStock());
        assertEquals(10L, afterPartialDrop.getMinStock());

        MedicineResponseDTO afterZero = medicineService.update(id, sampleRequest(0, 10));
        assertEquals(0L, afterZero.getStock());
        assertEquals(10L, afterZero.getMinStock());
    }

    @Test
    void sellAllowsDroppingBelowMinStockAndDownToZero() {
        UUID id = UUID.randomUUID();
        Medicine existing = sampleMedicine(id, 15, 10);
        when(medicineRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.of(existing));
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));

        MedicineResponseDTO afterSell10 = medicineService.sell(id, 10);
        assertEquals(5L, afterSell10.getStock());

        MedicineResponseDTO afterSellRemaining = medicineService.sell(id, 5);
        assertEquals(0L, afterSellRemaining.getStock());
    }

    @Test
    void sellRejectsQuantityGreaterThanAvailableStock() {
        UUID id = UUID.randomUUID();
        Medicine existing = sampleMedicine(id, 15, 10);
        when(medicineRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> medicineService.sell(id, 16));
        assertEquals("Not sufficient stock to sell. Available stock: 15, requested quantity: 16.", ex.getMessage());
        verify(medicineRepository, never()).save(any(Medicine.class));
    }

    @Test
    void sellRejectsNonPositiveQuantity() {
        UUID id = UUID.randomUUID();

        IllegalArgumentException exZero = assertThrows(IllegalArgumentException.class,
                () -> medicineService.sell(id, 0));
        assertEquals("Sell quantity must be greater than 0.", exZero.getMessage());

        IllegalArgumentException exNeg = assertThrows(IllegalArgumentException.class,
                () -> medicineService.sell(id, -3));
        assertEquals("Sell quantity must be greater than 0.", exNeg.getMessage());

        verify(medicineRepository, never()).findByIdAndDeletedFalse(any());
        verify(medicineRepository, never()).save(any(Medicine.class));
    }

    @Test
    void sellThrowsNotFoundForMissingMedicine() {
        UUID id = UUID.randomUUID();
        when(medicineRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> medicineService.sell(id, 5));
    }

    @Test
    void searchByNameReturnsMatchesIgnoringCaseAndTrimsInput() {
        Medicine match = sampleMedicine(UUID.randomUUID(), 15, 10);
        when(medicineRepository.findByDeletedFalseAndMedicineNameContainingIgnoreCase("telma"))
                .thenReturn(List.of(match));

        List<MedicineResponseDTO> results = medicineService.searchByName("  telma  ");

        assertEquals(1, results.size());
        assertEquals("Telma 40", results.get(0).getMedicineName());
        verify(medicineRepository).findByDeletedFalseAndMedicineNameContainingIgnoreCase("telma");
    }

    @Test
    void searchByNameReturnsEmptyListWhenNoMatch() {
        when(medicineRepository.findByDeletedFalseAndMedicineNameContainingIgnoreCase("unknown"))
                .thenReturn(List.of());

        List<MedicineResponseDTO> results = medicineService.searchByName("unknown");

        assertTrue(results.isEmpty());
    }

    @Test
    void searchByNameRejectsNullOrBlankName() {
        assertThrows(IllegalArgumentException.class, () -> medicineService.searchByName(null));
        assertThrows(IllegalArgumentException.class, () -> medicineService.searchByName("   "));
        verify(medicineRepository, never()).findByDeletedFalseAndMedicineNameContainingIgnoreCase(any());
    }
}
