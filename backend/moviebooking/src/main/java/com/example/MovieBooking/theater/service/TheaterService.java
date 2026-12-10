package com.example.MovieBooking.theater.service;

import com.example.MovieBooking.theater.dto.CreateTheaterRequest;
import com.example.MovieBooking.theater.dto.UpdateCancellationPolicyRequest;
import com.example.MovieBooking.theater.dto.UpdateTheaterRequest;
import com.example.MovieBooking.theater.dto.TheaterResponse;

import java.util.List;

public interface TheaterService {

    TheaterResponse createTheater(CreateTheaterRequest request);

    TheaterResponse getTheaterById(Long id);

    List<TheaterResponse> getAllTheaters();

    List<TheaterResponse> getActiveTheaters();

    List<TheaterResponse> getTheatersByCity(String city);

    TheaterResponse updateTheater(
            Long id,
            UpdateTheaterRequest request
    );

    TheaterResponse updateCancellationPolicy(
            Long id,
            UpdateCancellationPolicyRequest request
    );

//    TheaterResponse updateManager(
//            Long theaterId,
//            Long managerId
//    );

    void activateTheater(Long id);

    void deactivateTheater(Long id);

    void suspendTheater(Long id);
}
