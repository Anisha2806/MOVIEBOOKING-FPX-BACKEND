package com.example.MovieBooking.user.controller;

import com.example.MovieBooking.user.dto.request.ChangePasswordRequest;
import com.example.MovieBooking.user.dto.request.UpdateProfileRequest;
import com.example.MovieBooking.user.dto.response.UserResponse;
import com.example.MovieBooking.user.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final UserService userService;

    @GetMapping("/currentuser")
    public ResponseEntity<UserResponse> getCurrentUser(
            // this Authentication is spring security library it represents who has currently logged in and has its details

            Authentication authentication
    ) {
        UserResponse response = userService.getCurrentUser(authentication.getName());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/updateuser")
    public ResponseEntity<UserResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request
    ) {

        UserResponse response =
                userService.updateProfile(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);


    }
    @PutMapping("/changepassword")
    public ResponseEntity<Void> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request
    ) {

        userService.changePassword(
                authentication.getName(),
                request
        );

        //no content is used when the function succeeds and has nothing to return
        return ResponseEntity.noContent().build();
    }


}