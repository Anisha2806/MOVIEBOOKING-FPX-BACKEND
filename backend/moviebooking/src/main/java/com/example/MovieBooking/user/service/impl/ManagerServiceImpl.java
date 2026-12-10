package com.example.MovieBooking.user.service.impl;


import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.user.dto.request.CreateManagerRequest;
import com.example.MovieBooking.user.dto.response.ManagerResponse;
import com.example.MovieBooking.user.entity.Manager;
import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.mapper.ManagerMapper;
import com.example.MovieBooking.user.repository.ManagerRepository;
import com.example.MovieBooking.user.repository.UserRepository;
import com.example.MovieBooking.user.service.ManagerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ManagerServiceImpl implements ManagerService {

    private final ManagerRepository managerRepository;
    private final UserRepository userRepository;
    private final ManagerMapper managerMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public ManagerResponse createManager(
            CreateManagerRequest request
    ) {

        String email = request.email()
                .trim()
                .toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResourceConflictException(
                    "An account with this email already exists"
            );
        }

        User user =
                managerMapper.toUserEntity(request);

        user.setPassword(
                passwordEncoder.encode(
                        request.password()
                )
        );

        User savedUser =
                userRepository.save(user);

        Manager manager =
                managerMapper.toEntity(savedUser);

        Manager savedManager =
                managerRepository.save(manager);

        return managerMapper.toResponse(savedManager);
    }

    @Override
    public ManagerResponse getManagerById(Long id) {

        Manager manager =
                managerRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Manager not found"
                                )
                        );

        return managerMapper.toResponse(manager);
    }

    @Override
    public ManagerResponse getManagerByUserId(
            Long userId
    ) {

        Manager manager =
                managerRepository.findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Manager not found for user"
                                )
                        );

        return managerMapper.toResponse(manager);
    }

    @Override
    public ManagerResponse getManagerByEmail(
            String email
    ) {

        Manager manager =
                managerRepository
                        .findByUserEmailIgnoreCase(
                                email.trim()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Manager not found"
                                )
                        );

        return managerMapper.toResponse(manager);
    }

    @Override
    public ManagerResponse getManagerByTheaterId(
            Long theaterId
    ) {

        Manager manager =
                managerRepository.findByTheaterId(theaterId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Manager not found for theater"
                                )
                        );

        return managerMapper.toResponse(manager);
    }
}
