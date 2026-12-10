package com.example.MovieBooking.user.dto.response;

public record VerifyOtpResponse(
        String message,
        String resetToken
) {
}
