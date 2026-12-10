package com.example.MovieBooking.seat.dto.request;


import com.example.MovieBooking.seat.enums.SeatCategory;
import jakarta.validation.constraints.*;

public record CreateSeatRequest(

        @NotNull(message = "Screen ID is required")
        @Positive(message = "Screen ID must be positive")
        Long screenId,

        @NotBlank(message = "Row label is required")
        @Size(
                max = 10,
                message = "Row label cannot exceed 10 characters"
        )
        String rowLabel,

        @NotNull(message = "Seat number is required")
        @Positive(message = "Seat number must be positive")
        Integer seatNumber,

        @NotBlank(message = "Seat code is required")
        @Size(
                max = 20,
                message = "Seat code cannot exceed 20 characters"
        )
        String seatCode,

        @NotNull(message = "Seat category is required")
        SeatCategory category
) {
}