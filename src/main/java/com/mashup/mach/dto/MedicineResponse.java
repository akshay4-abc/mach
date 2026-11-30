package com.mashup.mach.dto;

import com.mashup.mach.Models.Medicine;
import java.time.LocalDateTime;

/**
 * Safe response representation of a medicine.
 * Does not expose the owning user or other persistence details.
 */
public record MedicineResponse(
        Long id,
        String name,
        int quantity,
        LocalDateTime createdAt
) {
    public static MedicineResponse from(Medicine medicine) {
        return new MedicineResponse(
                medicine.getId(),
                medicine.getName(),
                medicine.getQuantity(),
                medicine.getCreatedAt()
        );
    }
}
