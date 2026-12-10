package com.example.MovieBooking.user.service.impl;

import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.user.dto.request.*;
import com.example.MovieBooking.user.dto.response.UserResponse;
import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.enums.Role;
import com.example.MovieBooking.user.exception.InvalidOtpException;
import com.example.MovieBooking.user.exception.PasswordMisMatchException;
import com.example.MovieBooking.user.mapper.UserMapper;
import com.example.MovieBooking.user.repository.UserRepository;
import com.example.MovieBooking.user.service.UserService;
import com.example.MovieBooking.user.service.otp.OtpEmailService;
import com.example.MovieBooking.user.service.otp.OtpService;
import com.example.MovieBooking.user.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final OtpEmailService otpEmailService;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResourceConflictException(
                    "An account with this email already exists"
            );
        }

        User user = User.builder()
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone().trim())
                .role(Role.CUSTOMER)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    public UserResponse getCurrentUser(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User account not found"
                        )
                );


      //  userRepository.save(User.builder().build());

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(
            String email,
            UpdateProfileRequest request
    ) {

        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User account not found"
                        )
                );

        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(request.phone().trim());

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(
            String email,
            ChangePasswordRequest request
    ) {

        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User account not found"
                        )
                );

        boolean currentPasswordMatches =
                passwordEncoder.matches(
                        request.currentPassword(),
                        user.getPassword()
                );

        if (!currentPasswordMatches) {
            throw new PasswordMisMatchException(
                    "Current password is incorrect"
            );
        }

        if (!request.newPassword()
                .equals(request.confirmPassword())) {

            throw new PasswordMisMatchException(
                    "New password and confirm password do not match"
            );
        }

        if (passwordEncoder.matches(
                request.newPassword(),
                user.getPassword()
        )) {

            throw new PasswordMisMatchException(
                    "New password must be different from current password"
            );
        }

        user.setPassword(
                passwordEncoder.encode(request.newPassword())
        );
    }

    @Override
    public String forgotPassword(ForgotPasswordRequest request){
        String email=request.email().trim().toLowerCase();
        userRepository.findByEmailIgnoreCase(email).ifPresent(user->{
            if(!user.isEnabled()){
                return;
            }
            String otp=otpService.generateAndStoreOtp(email);
            otpEmailService.sendOtp(email,otp);

        });

        return "otp sent successfully";

    }

    @Override
    @Transactional
    public String resetPassword(
            ResetPasswordRequest request
    ) {

        String email =
                request.email()
                        .trim()
                        .toLowerCase();

        boolean validResetToken =
                otpService.isResetTokenValid(
                        email,
                        request.resetToken()
                );

        if (!validResetToken) {
            throw new InvalidOtpException(
                    "Reset token is invalid or has expired"
            );
        }

        if (!request.newPassword()
                .equals(request.confirmPassword())) {

            throw new PasswordMisMatchException(
                    "New password and confirm password do not match"
            );
        }

        User user =
                userRepository
                        .findByEmailIgnoreCase(email)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User account not found"
                                )
                        );

        if (passwordEncoder.matches(
                request.newPassword(),
                user.getPassword()
        )) {

            throw new PasswordMisMatchException(
                    "New password must be different from current password"
            );
        }

        user.setPassword(
                passwordEncoder.encode(
                        request.newPassword()
                )
        );


        otpService.removeResetToken(email);
        return "password resetting successful";
    }

    @Override
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }
    @Override
    public List<UserResponse> getCustomers() {

        return userRepository
                .findAllByRole(Role.CUSTOMER)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }
    @Override
    public List<UserResponse> searchUsers(
            Role role,
            String keyword
    ) {

        Specification<User> specification =
                Specification.where(
                        UserSpecification.hasRole(role)
                ).and(
                        UserSpecification.containsText(keyword)
                );

        return userRepository
                .findAll(specification)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }
    @Override
    public List<UserResponse> getManagers() {

        return userRepository
                .findAllByRole(Role.MANAGER)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " + id
                        )
                );

        return userMapper.toResponse(user);
    }
    @Override
    @Transactional
    public void enableUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " + id
                        )
                );

        user.setEnabled(true);
    }
    @Override
    @Transactional
    public void disableUser(Long id,String email) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " + id
                        )
                );

        if(user.getEmail().equalsIgnoreCase(email)){
            throw new ResourceConflictException("you cannot disable your own acc");
        }

        if(user.getRole()==Role.ADMIN&& user.isEnabled()){
            long activeAdminCount=userRepository.countByRoleAndEnabled(
                    Role.ADMIN,
                    true
            );
            if (activeAdminCount <= 1) {
                throw new ResourceConflictException(
                        "The last active administrator cannot be disabled"
                );
            }

        }
        user.setEnabled(false);
    }

    @Override
    public List<UserResponse> getEnabledUsers() {

        return userRepository
                .findAllByEnabled(true)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    public List<UserResponse> getDisabledUsers() {

        return userRepository
                .findAllByEnabled(false)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }
}
