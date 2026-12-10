package com.example.MovieBooking.security.config;

import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.enums.Role;
import com.example.MovieBooking.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class AdminDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        String adminEmail = "admin@gmail.com";

        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }

        User admin = User.builder()
                .firstName("System")
                .lastName("Administrator")
                .email(adminEmail)
                .password(passwordEncoder.encode("Admin@12345"))
                .phone("9999999999")
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        userRepository.save(admin);
    }
}

