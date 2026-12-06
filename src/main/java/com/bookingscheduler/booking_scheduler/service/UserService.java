package com.bookingscheduler.booking_scheduler.service;

import com.bookingscheduler.booking_scheduler.dto.CreateUserRequest;
import com.bookingscheduler.booking_scheduler.dto.UserResponse;
import com.bookingscheduler.booking_scheduler.enums.AccountStatus;
import com.bookingscheduler.booking_scheduler.enums.UserRole;
import com.bookingscheduler.booking_scheduler.exception.BusinessRuleException;
import com.bookingscheduler.booking_scheduler.exception.ResourceNotFoundException;
import com.bookingscheduler.booking_scheduler.model.User;
import com.bookingscheduler.booking_scheduler.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("Email already exists");
        }

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role() != null ? request.role() : UserRole.USER);
        user.setStatus(AccountStatus.ACTIVE);

        user= userRepository.save(user);
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id) {
        User user= userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("user not found"));

        return toUserResponse(user);
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }
}
