package com.example.MovieBooking.show.dto;

import com.example.MovieBooking.seat.enums.SeatCategory;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record CreateShowRequest(

        @NotNull(message = "Movie ID is required")
        Long movieId,

        @NotNull(message = "Start time is required")
        @Future(message = "Start time must be in the future")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        @Future(message = "End time must be in the future")
        LocalDateTime endTime,

        @NotNull(message = "Seat prices are required")
        Map<SeatCategory, BigDecimal> seatPrices
) {
}