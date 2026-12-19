package com.bookingscheduler.booking_scheduler.security;

import com.bookingscheduler.booking_scheduler.exception.ResourceNotFoundException;
import com.bookingscheduler.booking_scheduler.model.User;
import com.bookingscheduler.booking_scheduler.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {
    private final UserRepository userRepository;

    public CurrentUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof UserDetails userDetails)) {
            throw new ResourceNotFoundException("Authentication user not found");
        }

        return userRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .orElseThrow(()-> new ResourceNotFoundException("User not found"));
    }
}