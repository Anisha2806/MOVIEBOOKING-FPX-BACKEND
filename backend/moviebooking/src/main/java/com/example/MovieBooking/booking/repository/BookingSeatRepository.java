package com.example.MovieBooking.booking.repository;

import com.example.MovieBooking.booking.entity.BookingSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingSeatRepository
        extends JpaRepository<BookingSeat, Long> {

    // Get all seats belonging to a booking
    List<BookingSeat> findByBookingId(
            Long bookingId
    );

    // Get all booking records associated with a show seat
    List<BookingSeat> findByShowSeatId(
            Long showSeatId
    );

    // Check whether a show seat is already associated with a booking
    boolean existsByBookingIdAndShowSeatId(
            Long bookingId,
            Long showSeatId
    );

    // Get all booking seats for multiple show seats
    List<BookingSeat> findByShowSeatIdIn(
            List<Long> showSeatIds
    );
}