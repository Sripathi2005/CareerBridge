package com.careerbridge.security;

import com.careerbridge.entity.Student;
import com.careerbridge.entity.User;
import com.careerbridge.exception.AccessForbiddenException;
import com.careerbridge.repository.StudentRepository;
import com.careerbridge.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityContextHelper {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public SecurityContextHelper(UserRepository userRepository, StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    public Optional<CustomUserDetails> getCurrentUserDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }
        if (auth.getPrincipal() instanceof CustomUserDetails details) {
            return Optional.of(details);
        }
        return Optional.empty();
    }

    public Long getCurrentUserId() {
        return getCurrentUserDetails()
                .map(CustomUserDetails::getUserId)
                .orElseThrow(() -> new AccessForbiddenException("Authentication required"));
    }

    public User getCurrentUser() {
        Long userId = getCurrentUserId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new AccessForbiddenException("Authenticated user not found"));
    }

    public Student getCurrentStudent() {
        Long userId = getCurrentUserId();
        return studentRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new AccessForbiddenException("Student profile not found for current user"));
    }
}
