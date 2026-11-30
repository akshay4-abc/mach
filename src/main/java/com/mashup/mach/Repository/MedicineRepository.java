package com.mashup.mach.Repository;

import com.mashup.mach.Models.MedUser;
import com.mashup.mach.Models.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    long countByOwner(MedUser owner);
    boolean existsByNameIgnoreCaseAndOwner(String name, MedUser owner);
    boolean existsByNameIgnoreCaseAndOwnerAndIdNot(String name, MedUser owner, Long id);
    Optional<Medicine> findByIdAndOwner(Long id, MedUser owner);
    Page<Medicine> findByOwnerOrderByIdDesc(MedUser owner, Pageable pageable);
    Page<Medicine> findByOwnerAndNameContainingIgnoreCaseOrderByIdDesc(MedUser owner, String name, Pageable pageable);
}