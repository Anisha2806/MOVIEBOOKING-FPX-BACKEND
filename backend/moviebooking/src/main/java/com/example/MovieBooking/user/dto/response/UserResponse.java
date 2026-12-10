package com.example.MovieBooking.user.dto.response;

import com.example.MovieBooking.user.enums.Role;

import java.time.LocalDateTime;

public record UserResponse(

        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Role role,
        boolean enabled,
        LocalDateTime createdAt
) {
}