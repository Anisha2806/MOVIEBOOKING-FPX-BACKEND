package com.example.MovieBooking.seat.service;

import com.example.MovieBooking.seat.dto.request.CreateSeatRequest;
import com.example.MovieBooking.seat.dto.request.GenerateSeatsRequest;
import com.example.MovieBooking.seat.dto.request.UpdateSeatRequest;
import com.example.MovieBooking.seat.dto.response.SeatResponse;
import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.seat.enums.SeatStatus;

import java.util.List;

public interface SeatService {

    SeatResponse createSeat(
            CreateSeatRequest request
    );

    SeatResponse getSeatById(
            Long id
    );

    List<SeatResponse> getAllSeats();

    List<SeatResponse> getSeatsByScreenId(
            Long screenId
    );

    List<SeatResponse> getActiveSeatsByScreenId(
            Long screenId
    );

    List<SeatResponse> getSeatsByScreenAndCategory(
            Long screenId,
            SeatCategory category
    );

    List<SeatResponse> getSeatsByScreenAndStatus(
            Long screenId,
            SeatStatus status
    );

    SeatResponse updateSeat(
            Long id,
            UpdateSeatRequest request
    );

    void activateSeat(
            Long id
    );

    void blockSeat(
            Long id
    );
    List<SeatResponse> generateSeats(
            Long theaterId,
            Long screenId,
            GenerateSeatsRequest request
    );
}