package com.mashup.mach.service;

import com.mashup.mach.Models.MedUser;
import com.mashup.mach.Repository.MedRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final MedRepository medUserRepository;

    public CustomUserDetailsService(MedRepository medUserRepository) {
        this.medUserRepository = medUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    	MedUser user = medUserRepository.findByEmail(email.trim().toLowerCase())
    	        .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return User.withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }
}