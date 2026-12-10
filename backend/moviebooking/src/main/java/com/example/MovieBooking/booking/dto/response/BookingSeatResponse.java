package com.example.MovieBooking.booking.dto.response;

import java.math.BigDecimal;

public record BookingSeatResponse(

        Long id,

        Long showSeatId,

        Long seatId,

        String rowLabel,

        Integer seatNumber,

        String seatCode,

        BigDecimal price
) {
}