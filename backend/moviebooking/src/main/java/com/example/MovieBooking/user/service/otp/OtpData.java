package com.example.MovieBooking.user.service.otp;


import java.time.LocalDateTime;

public record OtpData(
        String otpHash,
        LocalDateTime expiresAt,
        int attempts
) {

    public OtpData incrementAttempts() {
        return new OtpData(
                otpHash,
                expiresAt,
                attempts + 1
        );
    }
}
