package com.example.MovieBooking.user.mapper;

import com.example.MovieBooking.user.dto.request.CreateManagerRequest;
import com.example.MovieBooking.user.dto.response.ManagerResponse;
import com.example.MovieBooking.user.entity.Manager;
import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.enums.Role;
import org.springframework.stereotype.Component;

@Component
public class ManagerMapper {

    public User toUserEntity(CreateManagerRequest request) {

        return User.builder()
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .email(request.email().trim().toLowerCase())
                .password(request.password())
                .phone(request.phone().trim())
                .role(Role.MANAGER)
                .enabled(true)
                .build();
    }

    public Manager toEntity(User user) {

        return Manager.builder()
                .user(user)
                .build();
    }

    public ManagerResponse toResponse(Manager manager) {

        return new ManagerResponse(
                manager.getId(),
                manager.getUser().getId(),
                manager.getUser().getFirstName(),
                manager.getUser().getLastName(),
                manager.getUser().getEmail(),
                manager.getUser().getPhone(),
                manager.getTheater() != null
                        ? manager.getTheater().getId()
                        : null,
                manager.getTheater() != null
                        ? manager.getTheater().getName()
                        : null
        );
    }
}