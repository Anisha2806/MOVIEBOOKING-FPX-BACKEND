package com.example.MovieBooking.user.service.impl;

import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.user.dto.request.LoginRequest;
import com.example.MovieBooking.user.dto.response.AuthResponse;
import com.example.MovieBooking.user.dto.response.UserResponse;
import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.mapper.UserMapper;
import com.example.MovieBooking.user.repository.UserRepository;
import com.example.MovieBooking.user.service.AuthService;
import com.example.MovieBooking.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

private final UserMapper userMapper;
private final AuthenticationManager authenticationManager;
private final UserRepository userRepository;
    private final JwtService jwtService;

    @Override
    public AuthResponse login(LoginRequest request){
        String email=request.email().trim().toLowerCase();

        Authentication authentication=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email,request.password()));

        User user=userRepository.findByEmailIgnoreCase(email).orElseThrow(()->new ResourceNotFoundException("User account not found"));

        String accessToken= jwtService.generateToken(authentication.getName());
        UserResponse userResponse=userMapper.toResponse(user);
        return new AuthResponse(accessToken,"Bearer",userResponse);



    }

}
