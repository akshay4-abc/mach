package com.mashup.mach.dto;

import jakarta.validation.constraints.*;

public class MedicineRequest {

    @NotBlank(message = "Medicine name is required")
    private String name;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer quantity;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}