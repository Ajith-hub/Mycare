package com.mycare.usermanagement.config;

import com.mycare.usermanagement.entity.User;
import com.mycare.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create admin user if not exists
        if (!userRepository.existsByEmail("admin@mycare.com")) {
            User admin = User.builder()
                    .name("System Admin")
                    .email("admin@mycare.com")
                    .password(passwordEncoder.encode("admin123"))
                    .gender(User.Gender.OTHER)
                    .ipAddress("127.0.0.1")
                    .country("Local")
                    .role(User.Role.ADMIN)
                    .build();
            
            userRepository.save(admin);
            log.info("Admin user created with email: admin@mycare.com and password: admin123");
        }
    }
}