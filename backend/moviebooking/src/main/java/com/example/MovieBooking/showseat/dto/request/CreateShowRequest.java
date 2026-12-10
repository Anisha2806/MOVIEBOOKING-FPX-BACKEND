package com.example.MovieBooking.showseat.dto.request;

import com.example.MovieBooking.seat.enums.SeatCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record CreateShowRequest(

        @NotNull(message = "Movie ID is required")
        @Positive(message = "Movie ID must be positive")
        Long movieId,

        @NotNull(message = "Start time is required")
        @Future(message = "Start time must be in the future")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        @Future(message = "End time must be in the future")
        LocalDateTime endTime,

        @NotNull(message = "Seat prices are required")
        @Valid
        Map<SeatCategory, BigDecimal> seatPrices
) {
}