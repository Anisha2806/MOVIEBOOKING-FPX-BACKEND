package com.example.MovieBooking.showseat.dto.response;

import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.showseat.enums.ShowSeatStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowSeatResponse(

        Long id,

        Long showId,

        Long seatId,

        String rowLabel,

        Integer seatNumber,

        String seatCode,

        SeatCategory category,

        BigDecimal price,

        ShowSeatStatus status,

        LocalDateTime lockUntil
) {
}