package com.example.MovieBooking.booking.dto.mapper;

import com.example.MovieBooking.booking.dto.response.BookingResponse;
import com.example.MovieBooking.booking.dto.response.BookingSeatResponse;
import com.example.MovieBooking.booking.entity.Booking;
import com.example.MovieBooking.booking.entity.BookingSeat;
import com.example.MovieBooking.show.entity.Show;
import com.example.MovieBooking.showseat.entity.ShowSeat;
import com.example.MovieBooking.user.entity.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class BookingMapper {

    
    // CREATE BOOKING ENTITY
    

    public Booking toEntity(
            String bookingReference,
            User user,
            Show show,
            BigDecimal subtotal,
            BigDecimal convenienceFee,
            BigDecimal tax,
            BigDecimal totalAmount,
            Boolean cancellationAllowed,
            Integer cancellationDeadlineMinutes,
            BigDecimal refundPercentage
    ) {

        return Booking.builder()
                .bookingReference(bookingReference)
                .user(user)
                .show(show)
                .subtotal(subtotal)
                .convenienceFee(convenienceFee)
                .tax(tax)
                .totalAmount(totalAmount)
                .cancellationAllowed(cancellationAllowed)
                .cancellationDeadlineMinutes(
                        cancellationDeadlineMinutes
                )
                .refundPercentage(refundPercentage)
                .build();
    }


    
    // CREATE BOOKING SEAT ENTITY
    

    public BookingSeat toSeatEntity(
            Booking booking,
            ShowSeat showSeat
    ) {

        return BookingSeat.builder()
                .booking(booking)
                .showSeat(showSeat)
                .price(showSeat.getPrice())
                .build();
    }


    
    // BOOKING SEAT → RESPONSE
    

    public BookingSeatResponse toSeatResponse(
            BookingSeat bookingSeat
    ) {

        ShowSeat showSeat =
                bookingSeat.getShowSeat();

        return new BookingSeatResponse(
                bookingSeat.getId(),
                showSeat.getId(),
                showSeat.getSeat().getId(),
                showSeat.getSeat().getRowLabel(),
                showSeat.getSeat().getSeatNumber(),
                showSeat.getSeat().getSeatCode(),
                bookingSeat.getPrice()
        );
    }


    
    // BOOKING → RESPONSE
    

    public BookingResponse toResponse(
            Booking booking,
            List<BookingSeat> bookingSeats
    ) {

        List<BookingSeatResponse> seats =
                bookingSeats.stream()
                        .map(this::toSeatResponse)
                        .toList();

        return new BookingResponse(
                booking.getId(),

                booking.getBookingReference(),
                booking.getUser().getId(),
                booking.getShow().getId(),
                booking.getSubtotal(),
                booking.getConvenienceFee(),
                booking.getTax(),
                booking.getTotalAmount(),
                booking.getCancellationAllowed(),
                booking.getCancellationDeadlineMinutes(),
                booking.getRefundPercentage(),
                booking.getStatus(),
                seats,
                booking.getCreatedAt(),
                booking.getUpdatedAt(),
                booking.getSellerOrderNo()
        );
    }
}