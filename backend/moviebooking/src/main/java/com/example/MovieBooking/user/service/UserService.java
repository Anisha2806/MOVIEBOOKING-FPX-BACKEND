package com.example.MovieBooking.user.service;

import com.example.MovieBooking.user.dto.request.*;
import com.example.MovieBooking.user.dto.response.UserResponse;
import com.example.MovieBooking.user.enums.Role;
import org.springframework.stereotype.Service;

import java.util.List;


public interface UserService {

    UserResponse register(RegisterRequest request);

    UserResponse getCurrentUser(String email);

    UserResponse updateProfile(
            String email,
            UpdateProfileRequest request
    );

    void changePassword(
            String email,
            ChangePasswordRequest request
    );
    String resetPassword(ResetPasswordRequest request);
    String forgotPassword(ForgotPasswordRequest request);


    List<UserResponse> getAllUsers();

    List<UserResponse> getCustomers();

    List<UserResponse> searchUsers(Role role , String keyword);

    List<UserResponse> getManagers();

    UserResponse getUserById(Long id);

    void enableUser(Long id);

    void disableUser(Long id,String email);

    List<UserResponse> getEnabledUsers();

    List<UserResponse> getDisabledUsers();
}