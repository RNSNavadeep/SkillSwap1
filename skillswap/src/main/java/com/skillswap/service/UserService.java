package com.skillswap.service;

import com.skillswap.dto.PasswordChangeRequest;
import com.skillswap.dto.ProfileUpdateRequest;
import com.skillswap.entity.User;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.ReviewRepository;
import com.skillswap.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ExchangeRepository exchangeRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       ExchangeRepository exchangeRepository,
                       ReviewRepository reviewRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.exchangeRepository = exchangeRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    @Transactional
    public User updateProfile(Long userId, ProfileUpdateRequest form) {
        User user = getById(userId);
        user.setFullName(form.getFullName().trim());
        user.setCollegeOrOrganization(form.getCollegeOrOrganization().trim());
        user.setLocation(form.getLocation().trim());
        user.setBio(form.getBio() != null ? form.getBio().trim() : "");
        if (form.getAvatarUrl() != null && !form.getAvatarUrl().isBlank()) {
            user.setAvatarUrl(form.getAvatarUrl().trim());
        } else {
            user.setAvatarUrl(null);
        }
        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = getById(userId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessValidationException("Current password is incorrect.");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessValidationException("New password and confirmation do not match.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public long getCompletedExchangeCount(Long userId) {
        return exchangeRepository.countByParticipantIdAndStatuses(userId, List.of(ExchangeStatus.COMPLETED));
    }

    @Transactional(readOnly = true)
    public double getAverageRating(Long userId) {
        Double avg = reviewRepository.findAverageRatingByUserId(userId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    @Transactional(readOnly = true)
    public long getReviewCount(Long userId) {
        return reviewRepository.countByReviewedUserId(userId);
    }
}
