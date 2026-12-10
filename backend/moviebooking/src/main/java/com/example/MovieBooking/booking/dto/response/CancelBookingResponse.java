package com.example.MovieBooking.booking.dto.response;

import com.example.MovieBooking.booking.enums.BookingStatus;

import java.math.BigDecimal;

public record CancelBookingResponse(

        String bookingReference,

        BookingStatus bookingStatus,

        BigDecimal bookingAmount,

        BigDecimal refundPercentage,

        BigDecimal refundAmount,

        String message
) {
}