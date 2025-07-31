package com.mycare.usermanagement.dto;

import com.mycare.usermanagement.entity.User.Gender;
import com.mycare.usermanagement.entity.User.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {
    private Long id;
    private String name;
    private String email;
    private Gender gender;
    private String ipAddress;
    private String country;
    private Role role;
    private LocalDateTime createdAt;
}