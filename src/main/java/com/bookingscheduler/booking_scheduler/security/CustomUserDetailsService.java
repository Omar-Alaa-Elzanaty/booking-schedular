package com.bookingscheduler.booking_scheduler.security;

import com.bookingscheduler.booking_scheduler.enums.AccountStatus;
import com.bookingscheduler.booking_scheduler.model.User;
import com.bookingscheduler.booking_scheduler.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user= userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(()-> new UsernameNotFoundException(email));

        boolean disabled=user.getStatus() != AccountStatus.ACTIVE;

        return org.springframework.security.core.userdetails.User
                .builder()
                .username(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .disabled(disabled)
                .build();


    }
}
