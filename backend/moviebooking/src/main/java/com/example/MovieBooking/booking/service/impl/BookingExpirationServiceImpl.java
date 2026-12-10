package com.example.MovieBooking.booking.service.impl;

import com.example.MovieBooking.booking.entity.Booking;
import com.example.MovieBooking.booking.entity.BookingSeat;
import com.example.MovieBooking.booking.enums.BookingStatus;
import com.example.MovieBooking.booking.repository.BookingRepository;
import com.example.MovieBooking.booking.repository.BookingSeatRepository;
import com.example.MovieBooking.booking.service.BookingExpirationService;
import com.example.MovieBooking.payment.entity.Payment;
import com.example.MovieBooking.payment.enums.PaymentStatus;
import com.example.MovieBooking.payment.repository.PaymentRepository;
import com.example.MovieBooking.showseat.entity.ShowSeat;
import com.example.MovieBooking.showseat.enums.ShowSeatStatus;
import com.example.MovieBooking.showseat.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Comparator;
@Service
@RequiredArgsConstructor
@Slf4j
public class BookingExpirationServiceImpl
        implements BookingExpirationService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PaymentRepository paymentRepository;
    private final Clock clock;

    @Override
    @Transactional
    public void expirePendingBookings() {

        LocalDateTime now = LocalDateTime.now(clock);

        List<Booking> bookings =
                bookingRepository.findBookingsWithExpiredSeatLocks(
                        now,
                        List.of(
                                BookingStatus.PENDING
                               // BookingStatus.PAYMENT_PENDING
                        )
                );

        for (Booking booking : bookings) {

            expireBooking(booking, now);
        }
    }

//    private void expireBooking(
//            Booking booking,
//            LocalDateTime now
//    ) {
//
//        log.info(
//                "Expiring booking: bookingId={}, reference={}",
//                booking.getId(),
//                booking.getBookingReference()
//        );
//
//        List<BookingSeat> bookingSeats =
//                bookingSeatRepository.findByBookingId(
//                        booking.getId()
//                );
//
//        /*
//         * Lock every ShowSeat before changing it.
//         *
//         * This is important because an FPX IPN could arrive
//         * at almost the same time.
//         */
//        for (BookingSeat bookingSeat : bookingSeats) {
//
//            ShowSeat showSeat =
//                    showSeatRepository
//                            .findByIdForUpdate(
//                                    bookingSeat
//                                            .getShowSeat()
//                                            .getId()
//                            )
//                            .orElse(null);
//
//            if (showSeat == null) {
//                log.warn(
//                        "ShowSeat not found while expiring booking: bookingId={}, bookingSeatId={}",
//                        booking.getId(),
//                        bookingSeat.getId()
//                );
//
//                continue;
//            }
//
//            /*
//             * Only release the seat if this booking/user
//             * still owns the lock.
//             */
//            if (showSeat.getStatus() == ShowSeatStatus.LOCKED
//                    && booking.getUser().getId()
//                    .equals(showSeat.getLockedBy())
//                    && showSeat.getLockUntil() != null
//                    && !showSeat.getLockUntil().isAfter(now)) {
//
//                showSeat.setStatus(
//                        ShowSeatStatus.AVAILABLE
//                );
//
//                showSeat.setLockedBy(null);
//                showSeat.setLockUntil(null);
//
//                log.info(
//                        "Released expired seat: showSeatId={}, bookingId={}",
//                        showSeat.getId(),
//                        booking.getId()
//                );
//            }
//        }
//
//        /*
//         * Check payment before expiring the booking.
//         */
//        Payment payment =
//                paymentRepository
//                        .findByBookingId(booking.getId())
//                        .orElse(null);
//
//        if (payment != null) {
//
//            /*
//             * Never expire a booking whose payment has already
//             * successfully completed.
//             */
//            if (payment.getStatus() == PaymentStatus.SUCCESS) {
//
//                log.warn(
//                        "Booking has successful payment and expired seat lock. " +
//                                "Skipping expiration and requiring reconciliation. " +
//                                "bookingId={}, paymentId={}",
//                        booking.getId(),
//                        payment.getId()
//                );
//
//                payment.setStatus(
//                        PaymentStatus.RECONCILIATION_REQUIRED
//                );
//
//                booking.setStatus(
//                        BookingStatus.PAYMENT_RECEIVED_PENDING_BOOKING
//                );
//
//                paymentRepository.save(payment);
//
//                return;
//            }
//
//            /*
//             * A payment that is still pending when the seat lock
//             * expires should no longer be considered payable.
//             */
//            if (payment.getStatus() == PaymentStatus.PENDING) {
//
//                payment.setStatus(
//                        PaymentStatus.CANCELLED
//                );
//
//                paymentRepository.save(payment);
//            }
//        }
//
//        booking.setStatus(
//                BookingStatus.EXPIRED
//        );
//
//        bookingRepository.save(booking);
//
//        log.info(
//                "Booking expired successfully: bookingId={}, reference={}",
//                booking.getId(),
//                booking.getBookingReference()
//        );
//    }

    private void expireBooking(
            Booking booking,
            LocalDateTime now
    ) {

        /*
         * The initial query only identifies candidates.
         * The booking may have changed since that query.
         *
         * Lock the Booking row and re-check its current state
         * before touching any seats.
         */
        Booking lockedBooking =
                bookingRepository
                        .findByIdForUpdate(booking.getId())
                        .orElse(null);

        if (lockedBooking == null) {
            log.warn(
                    "Booking not found while expiring: bookingId={}",
                    booking.getId()
            );
            return;
        }

        /*
         * Another transaction may have already completed,
         * cancelled, or otherwise changed this booking.
         *
         * In that case, this expiration attempt is stale.
         */
        if (lockedBooking.getStatus() != BookingStatus.PENDING) {

            log.info(
                    "Skipping expiration because booking is no longer PENDING: " +
                            "bookingId={}, status={}",
                    lockedBooking.getId(),
                    lockedBooking.getStatus()
            );

            return;
        }

        log.info(
                "Expiring booking: bookingId={}, reference={}",
                lockedBooking.getId(),
                lockedBooking.getBookingReference()
        );

        List<BookingSeat> bookingSeats =
                bookingSeatRepository.findByBookingId(
                        lockedBooking.getId()
                );

        /*
         * Lock seats in deterministic order.
         */
        List<BookingSeat> sortedBookingSeats =
                bookingSeats.stream()
                        .sorted(
                                Comparator.comparing(
                                        bookingSeat ->
                                                bookingSeat
                                                        .getShowSeat()
                                                        .getId()
                                )
                        )
                        .toList();

        for (BookingSeat bookingSeat : sortedBookingSeats) {

            Long showSeatId =
                    bookingSeat.getShowSeat().getId();

            ShowSeat showSeat =
                    showSeatRepository
                            .findByIdForUpdate(showSeatId)
                            .orElse(null);

            if (showSeat == null) {
                log.warn(
                        "ShowSeat not found while expiring booking: " +
                                "bookingId={}, showSeatId={}",
                        lockedBooking.getId(),
                        showSeatId
                );

                continue;
            }

            /*
             * Release only if this booking still owns
             * the expired seat lock.
             */
            if (showSeat.getStatus() == ShowSeatStatus.LOCKED
                    && lockedBooking.getUser().getId()
                    .equals(showSeat.getLockedBy())
                    && showSeat.getLockUntil() != null
                    && !showSeat.getLockUntil().isAfter(now)) {

                showSeat.setStatus(
                        ShowSeatStatus.AVAILABLE
                );

                showSeat.setLockedBy(null);
                showSeat.setLockUntil(null);

                log.info(
                        "Released expired seat: showSeatId={}, bookingId={}",
                        showSeatId,
                        lockedBooking.getId()
                );
            }
        }

        /*
         * Check payment after we have obtained the Booking lock.
         */
        Payment payment =
                paymentRepository
                        .findByBookingId(lockedBooking.getId())
                        .orElse(null);

        if (payment != null) {

            /*
             * Successful payment + expired booking state
             * means money may have been received but the booking
             * could not be confirmed safely.
             */
            if (payment.getStatus() == PaymentStatus.SUCCESS) {

                log.warn(
                        "Booking has successful payment and expired seat lock. " +
                                "Reconciliation required. bookingId={}, paymentId={}",
                        lockedBooking.getId(),
                        payment.getId()
                );

                payment.setStatus(
                        PaymentStatus.RECONCILIATION_REQUIRED
                );

                lockedBooking.setStatus(
                        BookingStatus.PAYMENT_RECEIVED_PENDING_BOOKING
                );

                paymentRepository.save(payment);

                return;
            }

            /*
             * Pending payment can no longer proceed because
             * the booking has expired.
             */
            if (payment.getStatus() == PaymentStatus.PENDING) {

                payment.setStatus(
                        PaymentStatus.CANCELLED
                );

                paymentRepository.save(payment);
            }
        }

        lockedBooking.setStatus(
                BookingStatus.EXPIRED
        );

        bookingRepository.save(lockedBooking);

        log.info(
                "Booking expired successfully: bookingId={}, reference={}",
                lockedBooking.getId(),
                lockedBooking.getBookingReference()
        );
    }
}