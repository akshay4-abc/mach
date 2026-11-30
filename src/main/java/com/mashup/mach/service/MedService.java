package com.mashup.mach.service;

import com.mashup.mach.dto.SignUpRequest;
import com.mashup.mach.Models.MedUser;
import com.mashup.mach.Repository.MedRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MedService {

    private final MedRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public MedService(MedRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public MedUser signup(SignUpRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        MedUser user = new MedUser();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(MedUser.Role.STORE_MANAGER);
        return userRepository.save(user);
    }
}