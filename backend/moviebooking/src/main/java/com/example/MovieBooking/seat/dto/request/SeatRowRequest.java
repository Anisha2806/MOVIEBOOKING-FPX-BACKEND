package com.example.MovieBooking.seat.dto.request;

import com.example.MovieBooking.seat.enums.SeatCategory;
import jakarta.validation.constraints.*;

public record SeatRowRequest(

        @NotBlank(message = "Row label is required")
        @Size(
                max = 10,
                message = "Row label cannot exceed 10 characters"
        )
        String rowLabel,

        @NotNull(message = "Start seat number is required")
        @Positive(message = "Start seat number must be positive")
        Integer startSeat,

        @NotNull(message = "End seat number is required")
        @Positive(message = "End seat number must be positive")
        Integer endSeat,

        @NotNull(message = "Seat category is required")
        SeatCategory category
) {

    @AssertTrue(message = "End seat number must be greater than or equal to start seat number")
    public boolean isValidSeatRange() {
        if (startSeat == null || endSeat == null) {
            return true;
        }

        return endSeat >= startSeat;
    }
}