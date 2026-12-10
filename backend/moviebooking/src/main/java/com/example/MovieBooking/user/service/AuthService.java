package com.example.MovieBooking.user.service;

import com.example.MovieBooking.user.dto.request.LoginRequest;
import com.example.MovieBooking.user.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse login(LoginRequest request);

}