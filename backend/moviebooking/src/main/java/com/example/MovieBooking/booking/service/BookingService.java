package com.example.MovieBooking.booking.service;

import com.example.MovieBooking.booking.dto.request.CreateBookingRequest;
import com.example.MovieBooking.booking.dto.response.BookingResponse;
import com.example.MovieBooking.booking.dto.response.CancelBookingResponse;

import java.util.List;

public interface BookingService {

    // Create a new booking and temporarily lock the selected seats
    BookingResponse createBooking(
            Long userId,
            CreateBookingRequest request
    );

    // Get a booking by internal ID
    BookingResponse getBookingById(
            Long id
    );

    // Get a booking using customer-facing reference
    BookingResponse getBookingByReference(
            String bookingReference
    );

    // Get all bookings of a user
    List<BookingResponse> getBookingsByUserId(
            Long userId
    );

    CancelBookingResponse cancelBooking(
            Long userId,
            String bookingReference
    );



}