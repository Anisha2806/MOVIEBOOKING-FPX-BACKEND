package com.example.MovieBooking.user.entity;

import java.time.LocalDateTime;

public record ResetToken(
        String token,
        String email,
        LocalDateTime expiresAt
) {

    public boolean isExpired(){
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
