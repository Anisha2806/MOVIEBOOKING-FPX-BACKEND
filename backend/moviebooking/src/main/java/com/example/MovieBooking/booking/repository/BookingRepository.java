package com.example.MovieBooking.booking.repository;
import com.example.MovieBooking.booking.entity.Booking;
import com.example.MovieBooking.booking.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    // Find booking using customer-facing booking reference
    Optional<Booking> findByBookingReference(
            String bookingReference
    );

    // Check whether a booking reference already exists
    boolean existsByBookingReference(
            String bookingReference
    );

    // Get all bookings belonging to a user
    List<Booking> findByUserId(
            Long userId
    );

    // Get bookings of a user by status
    List<Booking> findByUserIdAndStatus(
            Long userId,
            BookingStatus status
    );

    // Get all bookings for a particular show
    List<Booking> findByShowId(
            Long showId
    );

    // Get bookings for a show by status
    List<Booking> findByShowIdAndStatus(
            Long showId,
            BookingStatus status
    );

    // Find bookings by user and show
    List<Booking> findByUserIdAndShowId(
            Long userId,
            Long showId
    );

    // Find bookings by user, show and status
    List<Booking> findByUserIdAndShowIdAndStatus(
            Long userId,
            Long showId,
            BookingStatus status
    );

    @Query("""
    SELECT DISTINCT b
    FROM Booking b
    JOIN b.bookingSeats bs
    JOIN bs.showSeat ss
    WHERE b.status IN :statuses
      AND ss.status = ShowSeatStatus.LOCKED
      AND ss.lockUntil IS NOT NULL
      AND ss.lockUntil <= :now
""")
    List<Booking> findBookingsWithExpiredSeatLocks(
            @Param("now") LocalDateTime now,
            @Param("statuses") List<BookingStatus> statuses
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT b
    FROM Booking b
    WHERE b.id = :bookingId
""")
    Optional<Booking> findByIdForUpdate(
            @Param("bookingId") Long bookingId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT b
    FROM Booking b
    WHERE b.bookingReference = :bookingReference
""")
    Optional<Booking> findByBookingReferenceForUpdate(
            @Param("bookingReference") String bookingReference
    );
}
