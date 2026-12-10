package com.example.MovieBooking.user.service;

import com.example.MovieBooking.user.dto.request.CreateManagerRequest;
import com.example.MovieBooking.user.dto.response.ManagerResponse;

public interface ManagerService {

    ManagerResponse createManager(
            CreateManagerRequest request
    );

    ManagerResponse getManagerById(
            Long id
    );

    ManagerResponse getManagerByUserId(
            Long userId
    );

    ManagerResponse getManagerByEmail(
            String email
    );

    ManagerResponse getManagerByTheaterId(
            Long theaterId
    );
}
