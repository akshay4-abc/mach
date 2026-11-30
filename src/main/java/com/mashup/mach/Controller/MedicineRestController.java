package com.mashup.mach.Controller;

import com.mashup.mach.Models.Medicine;
import com.mashup.mach.dto.MedicineRequest;
import com.mashup.mach.dto.MedicineResponse;
import com.mashup.mach.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * JSON REST API for the authenticated user's medicine inventory.
 *
 * Existing Thymeleaf routes remain in MedicineController.
 */
@RestController
@RequestMapping("/api/medicines")
public class MedicineRestController {

    private final MedicineService medicineService;

    public MedicineRestController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    /**
     * GET /api/medicines?page=0&search=para
     * Returns a page of medicines belonging only to the signed-in user.
     */
    @GetMapping
    public Page<MedicineResponse> getMedicines(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String search,
            Principal principal) {

        if (page < 0) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page number cannot be negative");
        }

        return medicineService.getMedicines(principal.getName(), page, search)
                .map(MedicineResponse::from);
    }

    /**
     * GET /api/medicines/{id}
     */
    @GetMapping("/{id}")
    public MedicineResponse getMedicine(@PathVariable Long id, Principal principal) {
        Medicine medicine = medicineService.getMedicine(id, principal.getName());
        return MedicineResponse.from(medicine);
    }

    /**
     * POST /api/medicines
     * Request body: { "name": "Paracetamol", "quantity": 25 }
     */
    @PostMapping
    public ResponseEntity<MedicineResponse> addMedicine(
            @Valid @RequestBody MedicineRequest request,
            Principal principal) {

        Medicine created = medicineService.addMedicine(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MedicineResponse.from(created));
    }

    /**
     * PUT /api/medicines/{id}
     * Replaces the editable fields of an existing medicine.
     */
    @PutMapping("/{id}")
    public MedicineResponse updateMedicine(
            @PathVariable Long id,
            @Valid @RequestBody MedicineRequest request,
            Principal principal) {

        Medicine updated = medicineService.updateMedicine(id, request, principal.getName());
        return MedicineResponse.from(updated);
    }

    /**
     * DELETE /api/medicines/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedicine(@PathVariable Long id, Principal principal) {
        medicineService.deleteMedicine(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
