package com.example.MovieBooking.seat.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record GenerateSeatsRequest(

        @NotEmpty(message = "At least one row is required")
        List<@Valid SeatRowRequest> rows
) {
}