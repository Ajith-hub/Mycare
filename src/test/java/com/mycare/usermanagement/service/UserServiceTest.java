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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ExternalApiClient externalApiClient;

    @InjectMocks
    private UserService userService;

    private UserRegistrationDto registrationDto;
    private UserLoginDto loginDto;
    private User user;

    @BeforeEach
    void setUp() {
        registrationDto = UserRegistrationDto.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .password("password123")
                .gender(User.Gender.MALE)
                .build();

        loginDto = UserLoginDto.builder()
                .email("john.doe@example.com")
                .password("password123")
                .build();

        user = User.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .password("encodedPassword")
                .gender(User.Gender.MALE)
                .ipAddress("192.168.1.1")
                .country("United States")
                .role(User.Role.USER)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void registerUser_Success() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(externalApiClient.getIpAddress()).thenReturn("192.168.1.1");
        when(externalApiClient.getCountryFromIp(anyString())).thenReturn("United States");
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        UserResponseDto result = userService.registerUser(registrationDto);

        // Then
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john.doe@example.com", result.getEmail());
        assertEquals(User.Gender.MALE, result.getGender());
        assertEquals("192.168.1.1", result.getIpAddress());
        assertEquals("United States", result.getCountry());
        assertEquals(User.Role.USER, result.getRole());

        verify(userRepository).existsByEmail("john.doe@example.com");
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("password123");
        verify(externalApiClient).getIpAddress();
        verify(externalApiClient).getCountryFromIp("192.168.1.1");
    }

    @Test
    void registerUser_DuplicateEmail_ThrowsException() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        assertThrows(DuplicateEmailException.class, () -> {
            userService.registerUser(registrationDto);
        });

        verify(userRepository).existsByEmail("john.doe@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void validateUser_Success() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        // When
        UserResponseDto result = userService.validateUser(loginDto);

        // Then
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john.doe@example.com", result.getEmail());

        verify(userRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder).matches("password123", "encodedPassword");
    }

    @Test
    void validateUser_UserNotFound_ThrowsException() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(InvalidCredentialsException.class, () -> {
            userService.validateUser(loginDto);
        });

        verify(userRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void validateUser_InvalidPassword_ThrowsException() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // When & Then
        assertThrows(InvalidCredentialsException.class, () -> {
            userService.validateUser(loginDto);
        });

        verify(userRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder).matches("password123", "encodedPassword");
    }

    @Test
    void getAllUsers_Success() {
        // Given
        User user2 = User.builder()
                .id(2L)
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .password("encodedPassword")
                .gender(User.Gender.FEMALE)
                .ipAddress("192.168.1.2")
                .country("Canada")
                .role(User.Role.USER)
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findAll()).thenReturn(Arrays.asList(user, user2));

        // When
        List<UserResponseDto> result = userService.getAllUsers();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Doe", result.get(1).getName());

        verify(userRepository).findAll();
    }

    @Test
    void deleteUserByEmail_Success() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // When
        userService.deleteUserByEmail("john.doe@example.com");

        // Then
        verify(userRepository).existsByEmail("john.doe@example.com");
        verify(userRepository).deleteByEmail("john.doe@example.com");
    }

    @Test
    void deleteUserByEmail_UserNotFound_ThrowsException() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(false);

        // When & Then
        assertThrows(UserNotFoundException.class, () -> {
            userService.deleteUserByEmail("john.doe@example.com");
        });

        verify(userRepository).existsByEmail("john.doe@example.com");
        verify(userRepository, never()).deleteByEmail(anyString());
    }

    @Test
    void findByEmail_Success() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        // When
        User result = userService.findByEmail("john.doe@example.com");

        // Then
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john.doe@example.com", result.getEmail());

        verify(userRepository).findByEmail("john.doe@example.com");
    }

    @Test
    void findByEmail_UserNotFound_ThrowsException() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UserNotFoundException.class, () -> {
            userService.findByEmail("john.doe@example.com");
        });

        verify(userRepository).findByEmail("john.doe@example.com");
    }
}