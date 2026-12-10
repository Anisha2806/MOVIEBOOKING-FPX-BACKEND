package com.example.MovieBooking.seat.dto.response;


import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.seat.enums.SeatStatus;

import java.time.LocalDateTime;

public record SeatResponse(

        Long id,

        Long screenId,

        String rowLabel,

        Integer seatNumber,

        String seatCode,

        SeatCategory category,

        SeatStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}