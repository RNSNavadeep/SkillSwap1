package com.skillswap.service;

import com.skillswap.dto.RegisterRequest;
import com.skillswap.entity.User;
import com.skillswap.enums.Role;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerStudent(RegisterRequest request) {
        String cleanEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new BusinessValidationException("An account with this email already exists.");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessValidationException("Passwords do not match.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(cleanEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ROLE_USER);
        user.setCollegeOrOrganization(request.getCollegeOrOrganization().trim());
        user.setLocation(request.getLocation().trim());
        user.setBio(request.getBio() != null ? request.getBio().trim() : "");
        user.setActive(true);

        return userRepository.save(user);
    }
}
