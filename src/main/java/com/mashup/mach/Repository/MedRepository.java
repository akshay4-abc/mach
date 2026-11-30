package com.mashup.mach.Repository;

import com.mashup.mach.Models.MedUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MedRepository extends JpaRepository<MedUser, Long> {
    Optional<MedUser> findByEmail(String email);
    boolean existsByEmail(String email);
}