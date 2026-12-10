package com.example.MovieBooking.user.service.otp;

import com.example.MovieBooking.user.entity.ResetToken;
import com.example.MovieBooking.user.exception.InvalidOtpException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    // OTP will remain valid for 10 minutes
    private static final int OTP_EXPIRATION_MINUTES = 10;

    // Maximum number of incorrect OTP attempts
    private static final int MAX_ATTEMPTS = 5;
// it defines the expiration minutes of the reset token of otp
    private static final int RESET_TOKEN_EXPIRATION_MIN = 10;
    private final PasswordEncoder passwordEncoder;


     // ConcurrentHashMap is used instead of hashmap because multiple users
      //may request or verify OTPs at the same time.

    private final Map<String, OtpData> otpStore =
            new ConcurrentHashMap<>();


     //Stores reset tokens instead of the token value.
     //      Reset Token -> ResetToken

    private final Map<String, ResetToken> resetTokenStore =
            new ConcurrentHashMap<>();

    // Used to generate secure random OTPs
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateAndStoreOtp(String email) {

        String normalizedEmail = normalizeEmail(email);

        // Generate a six-digit OTP
        String otp = generateOtp();

        // Never store the actual OTP
        String otpHash = passwordEncoder.encode(otp);

        // OTP expires after 10 minutes
        LocalDateTime expiresAt =
                LocalDateTime.now()
                        .plusMinutes(OTP_EXPIRATION_MINUTES);

        OtpData otpData = new OtpData(
                otpHash,
                expiresAt,
                0
        );

        // Store the OTP information using the email as the key
        otpStore.put(normalizedEmail, otpData);

        // Return the plain OTP so it can be sent to the user's email
        return otp;
    }

    @Override
    public String verifyOtp(
            String email,
            String otp
    ) {

        String normalizedEmail =
                normalizeEmail(email);

        OtpData otpData =
                otpStore.get(normalizedEmail);

        if (otpData == null) {
            throw new InvalidOtpException(
                    "OTP is invalid or has expired"
            );
        }

        if (LocalDateTime.now()
                .isAfter(otpData.expiresAt())) {

            otpStore.remove(normalizedEmail);

            throw new InvalidOtpException(
                    "OTP is invalid or has expired"
            );
        }

        if (otpData.attempts() >= MAX_ATTEMPTS) {

            otpStore.remove(normalizedEmail);

            throw new InvalidOtpException(
                    "Maximum OTP attempts exceeded"
            );
        }

        boolean valid =
                passwordEncoder.matches(
                        otp,
                        otpData.otpHash()
                );

        if (!valid) {

            OtpData updatedOtpData =
                    otpData.incrementAttempts();

            if (updatedOtpData.attempts() >= MAX_ATTEMPTS) {

                otpStore.remove(normalizedEmail);

            } else {

                otpStore.put(
                        normalizedEmail,
                        updatedOtpData
                );
            }

            throw new InvalidOtpException(
                    "Invalid OTP"
            );
        }

        // it removes the otp once success or expired
        otpStore.remove(normalizedEmail);


       // Generate temporary password-reset token.

        String resetToken =
                UUID.randomUUID().toString();

        LocalDateTime expiresAt =
                LocalDateTime.now()
                        .plusMinutes(
                                RESET_TOKEN_EXPIRATION_MIN
                        );

        ResetToken token =
                new ResetToken(
                        resetToken,
                        normalizedEmail,
                        expiresAt
                );

        resetTokenStore.put(
                normalizedEmail,
                token
        );

        return resetToken;
    }
//    @Override
//    public void removeOtp(String email) {
//
//        String normalizedEmail = normalizeEmail(email);
//
//        otpStore.remove(normalizedEmail);
//    }

    private String generateOtp() {

        int otp = secureRandom.nextInt(
                100000,
                1000000
        );

        return String.valueOf(otp);
    }

    private String normalizeEmail(String email) {

        return email
                .trim()
                .toLowerCase();
    }


    @Override
    public boolean isResetTokenValid(
            String email,
            String resetToken
    ) {

        String normalizedEmail =
                normalizeEmail(email);

        ResetToken storedToken =
                resetTokenStore.get(normalizedEmail);

        if (storedToken == null) {
            return false;
        }

        if (storedToken.isExpired()) {

            resetTokenStore.remove(normalizedEmail);

            return false;
        }

        return storedToken.token()
                .equals(resetToken);
    }

    @Override
    public void removeResetToken(String email) {

        resetTokenStore.remove(
                normalizeEmail(email)
        );
    }
}