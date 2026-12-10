package com.example.MovieBooking.booking.controller;

import com.example.MovieBooking.booking.dto.request.CreateBookingRequest;
import com.example.MovieBooking.booking.dto.response.BookingResponse;
import com.example.MovieBooking.booking.dto.response.CancelBookingResponse;
import com.example.MovieBooking.booking.service.BookingService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class Booking {

    private final BookingService bookingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public BookingResponse createBooking(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateBookingRequest request
    ) {
        return bookingService.createBooking(
                userId,
                request
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public BookingResponse getBookingById(
            @PathVariable Long id
    ) {
        return bookingService.getBookingById(id);
    }

    @GetMapping("/reference/{bookingReference}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public BookingResponse getBookingByReference(
            @PathVariable String bookingReference
    ) {
        return bookingService.getBookingByReference(
                bookingReference
        );
    }

    @GetMapping("/user")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public List<BookingResponse> getUserBookings(
            @RequestHeader("X-User-Id") Long userId
    ) {
        return bookingService.getBookingsByUserId(userId);
    }


    @PostMapping("/reference/{bookingReference}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public CancelBookingResponse cancelBooking(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable String bookingReference
    ) {
        return bookingService.cancelBooking(
                userId,
                bookingReference
        );
    }
}