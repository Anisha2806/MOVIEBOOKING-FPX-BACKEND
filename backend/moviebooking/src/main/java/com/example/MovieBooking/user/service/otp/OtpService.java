package com.example.MovieBooking.user.service.otp;


public interface OtpService {

    String generateAndStoreOtp(String email);

    String verifyOtp(String email, String otp);


    boolean isResetTokenValid(
            String email,
            String resetToken
    );

    void removeResetToken(String email);

//    void removeOtp(String email);
}
