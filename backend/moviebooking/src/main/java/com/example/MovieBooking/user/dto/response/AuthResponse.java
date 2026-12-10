package com.example.MovieBooking.user.dto.response;

public record AuthResponse(

        String accessToken,
        String tokenType,
        UserResponse user
) {
}