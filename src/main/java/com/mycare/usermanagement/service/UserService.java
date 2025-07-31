package com.mycare.usermanagement.service;

import com.mycare.usermanagement.client.ExternalApiClient;
import com.mycare.usermanagement.dto.UserLoginDto;
import com.mycare.usermanagement.dto.UserRegistrationDto;
import com.mycare.usermanagement.dto.UserResponseDto;
import com.mycare.usermanagement.entity.User;
import com.mycare.usermanagement.exception.DuplicateEmailException;
import com.mycare.usermanagement.exception.InvalidCredentialsException;
import com.mycare.usermanagement.exception.UserNotFoundException;
import com.mycare.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ExternalApiClient externalApiClient;
    
    public UserResponseDto registerUser(UserRegistrationDto registrationDto) {
        log.debug("Registering new user with email: {}", registrationDto.getEmail());
        
        // Check if email already exists
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new DuplicateEmailException("Email already registered: " + registrationDto.getEmail());
        }
        
        // Get IP address and country
        String ipAddress = externalApiClient.getIpAddress();
        String country = externalApiClient.getCountryFromIp(ipAddress);
        
        // Create new user
        User user = User.builder()
                .name(registrationDto.getName())
                .email(registrationDto.getEmail())
                .password(passwordEncoder.encode(registrationDto.getPassword()))
                .gender(registrationDto.getGender())
                .ipAddress(ipAddress)
                .country(country)
                .role(User.Role.USER)
                .build();
                
        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());
        
        return mapToResponseDto(savedUser);
    }
    
    public UserResponseDto validateUser(UserLoginDto loginDto) {
        log.debug("Validating user with email: {}", loginDto.getEmail());
        
        User user = userRepository.findByEmail(loginDto.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
                
        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        
        log.info("User validated successfully: {}", user.getEmail());
        return mapToResponseDto(user);
    }
    
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        log.debug("Fetching all users");
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }
    
    public void deleteUserByEmail(String email) {
        log.debug("Deleting user with email: {}", email);
        
        if (!userRepository.existsByEmail(email)) {
            throw new UserNotFoundException("User not found with email: " + email);
        }
        
        userRepository.deleteByEmail(email);
        log.info("User deleted successfully: {}", email);
    }
    
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
    }
    
    private UserResponseDto mapToResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .gender(user.getGender())
                .ipAddress(user.getIpAddress())
                .country(user.getCountry())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}