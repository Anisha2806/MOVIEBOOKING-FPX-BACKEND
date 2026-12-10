package com.example.MovieBooking.booking.dto.response;

import com.example.MovieBooking.booking.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(

        Long id,

        String bookingReference,

        Long userId,

        Long showId,

        BigDecimal subtotal,

        BigDecimal convenienceFee,

        BigDecimal tax,

        BigDecimal totalAmount,

        Boolean cancellationAllowed,

        Integer cancellationDeadlineMinutes,

        BigDecimal refundPercentage,

        BookingStatus status,

        List<BookingSeatResponse> seats,

        LocalDateTime createdAt,

        LocalDateTime updatedAt,
        String sellerOrderNo
) {
}