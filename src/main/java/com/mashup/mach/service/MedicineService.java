package com.mashup.mach.service;

import com.mashup.mach.Models.MedUser;
import com.mashup.mach.Models.Medicine;
import com.mashup.mach.Repository.MedRepository;
import com.mashup.mach.Repository.MedicineRepository;
import com.mashup.mach.dto.MedicineRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MedicineService {

    public static final int MAX_MEDICINES = 5;
    public static final int PAGE_SIZE = 2;

    private final MedicineRepository medicineRepository;
    private final MedRepository medUserRepository;

    public MedicineService(MedicineRepository medicineRepository, MedRepository medUserRepository) {
        this.medicineRepository = medicineRepository;
        this.medUserRepository = medUserRepository;
    }

    public Medicine addMedicine(MedicineRequest request, String email) {
        MedUser owner = findUser(email);

        if (medicineRepository.countByOwner(owner) >= MAX_MEDICINES) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Limit reached: you can add only up to " + MAX_MEDICINES + " medicines");
        }

        String name = request.getName().trim();
        if (medicineRepository.existsByNameIgnoreCaseAndOwner(name, owner)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Medicine already exists");
        }

        Medicine medicine = new Medicine();
        medicine.setName(name);
        medicine.setQuantity(request.getQuantity());
        medicine.setOwner(owner);
        return medicineRepository.save(medicine);
    }

    public Page<Medicine> getMedicines(String email, int page, String search) {
        MedUser owner = findUser(email);
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE);
        if (search == null || search.isBlank()) {
            return medicineRepository.findByOwnerOrderByIdDesc(owner, pageable);
        }
        return medicineRepository.findByOwnerAndNameContainingIgnoreCaseOrderByIdDesc(owner, search.trim(), pageable);
    }

    public long countMedicines(String email) {
        return medicineRepository.countByOwner(findUser(email));
    }

    public Medicine getMedicine(Long id, String email) {
        MedUser owner = findUser(email);
        return medicineRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found"));
    }

    public Medicine updateMedicine(Long id, MedicineRequest request, String email) {
        MedUser owner = findUser(email);
        Medicine medicine = medicineRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found"));

        String name = request.getName().trim();
        if (medicineRepository.existsByNameIgnoreCaseAndOwnerAndIdNot(name, owner, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Medicine already exists");
        }

        medicine.setName(name);
        medicine.setQuantity(request.getQuantity());
        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id, String email) {
        MedUser owner = findUser(email);
        Medicine medicine = medicineRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found"));
        medicineRepository.delete(medicine);
    }

    private MedUser findUser(String email) {
        return medUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}