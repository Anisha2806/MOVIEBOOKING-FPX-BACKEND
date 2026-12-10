package com.example.MovieBooking.user.controller;

import com.example.MovieBooking.user.dto.request.ResetPasswordRequest;
import com.example.MovieBooking.user.dto.request.ForgotPasswordRequest;
import com.example.MovieBooking.user.dto.request.LoginRequest;
import com.example.MovieBooking.user.dto.request.RegisterRequest;
import com.example.MovieBooking.user.dto.request.VerifyOtpRequest;
import com.example.MovieBooking.user.dto.response.AuthResponse;
import com.example.MovieBooking.user.dto.response.UserResponse;
import com.example.MovieBooking.user.dto.response.VerifyOtpResponse;
import com.example.MovieBooking.user.service.AuthService;
import com.example.MovieBooking.user.service.UserService;
import com.example.MovieBooking.user.service.otp.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
private final UserService userService;
private final OtpService otpService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request){

        UserResponse response=userService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);

    }

    @PostMapping("/login")

    //Response entity will contain all http info like http status,http header and body
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
        AuthResponse response= authService.login(request);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/forgotpassword")
    public ResponseEntity<String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request){
      String message= userService.forgotPassword(request);

        //accepted - 202 which means otp request has been accepted and being processed
        //nocontent- 204 which means the operation is completed successfully but has nothing to return in body
        return ResponseEntity.accepted().body(message);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<VerifyOtpResponse> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request
    ) {

        String resetToken =
                otpService.verifyOtp(
                        request.email(),
                        request.otp()
                );

        VerifyOtpResponse response =
                new VerifyOtpResponse(
                        "OTP verified successfully",
                        resetToken
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {

      String message=  userService.resetPassword(request);

        return ResponseEntity.accepted().body(message);
    }
}
