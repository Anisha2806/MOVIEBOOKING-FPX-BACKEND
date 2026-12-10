//package com.example.MovieBooking.payment.service;
//
//import com.example.MovieBooking.booking.entity.Booking;
//import com.example.MovieBooking.booking.enums.BookingStatus;
//import com.example.MovieBooking.booking.entity.BookingSeat;
//import com.example.MovieBooking.booking.repository.BookingSeatRepository;
//import com.example.MovieBooking.exception.PaymentReconciliationRequiredException;
//import com.example.MovieBooking.payment.config.MobiProperties;
//import com.example.MovieBooking.payment.dto.request.FpxIpnRequest;
//import com.example.MovieBooking.payment.entity.Payment;
//import com.example.MovieBooking.payment.enums.PaymentStatus;
//import com.example.MovieBooking.payment.repository.PaymentRepository;
//import com.example.MovieBooking.showseat.entity.ShowSeat;
//import com.example.MovieBooking.showseat.enums.ShowSeatStatus;
//import com.example.MovieBooking.showseat.repository.ShowSeatRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class FpxIpnService {
//
//    private final PaymentRepository paymentRepository;
//    private final BookingSeatRepository bookingSeatRepository;
//    private final ShowSeatRepository showSeatRepository;
//
//    private final MobiChecksumService mobiChecksumService;
//    private final MobiProperties mobiProperties;
//
//  //  @Transactional
////    public PaymentStatus handleIpn(FpxIpnRequest request) {
////
////        // 1. Validate required IPN fields
////        validateBasic(request);
////
////
////        boolean validChecksum = mobiChecksumService.verifyChecksum(
////                request.getFpx_checkSum(),
////                request.getFpx_txnAmount(),
////                request.getFpx_sellerOrderNo(),
////                mobiProperties.getSubMid()
////        );
////
////        if (!validChecksum) {
////            throw new IllegalArgumentException("Invalid Mobi checksum");
////        }
////        Payment payment = paymentRepository.findBySellerOrderNo(request.getFpx_sellerOrderNo())
////                .orElseThrow(() -> new IllegalArgumentException(
////                        "Payment not found for seller order number: " + request.getFpx_sellerOrderNo()));
////
////        if (payment.getStatus() == PaymentStatus.SUCCESS || payment.getStatus() == PaymentStatus.FAILED) {
////            return payment.getStatus();
////        }
////
////        if (!request.getFpx_sellerOrderNo().equals(payment.getBooking().getSellerOrderNo())) {
////            throw new IllegalStateException("Seller order number does not match booking");
////        }
////
////        BigDecimal mobiAmount;
////        try {
////            mobiAmount = new BigDecimal(request.getFpx_txnAmount()).setScale(2);
////        } catch (NumberFormatException e) {
////            throw new IllegalArgumentException("Invalid transaction amount", e);
////        }
////
////        if (payment.getAmount().setScale(2).compareTo(mobiAmount) != 0) {
////            throw new IllegalStateException("Payment amount mismatch");
////        }
////
////        if (request.getFpx_txnCurrency() != null
////                && !"MYR".equalsIgnoreCase(request.getFpx_txnCurrency())) {
////            throw new IllegalStateException("Invalid transaction currency");
////        }
////
////        payment.setFpxTxnId(request.getFpx_fpxTxnId());
////        payment.setRrn(request.getFpx_fpxTxnId());
////        payment.setTxnId(request.getFpx_sellerExOrderNo());
////        payment.setDebitAuthCode(request.getFpx_debitAuthCode());
////        payment.setCreditAuthCode(request.getFpx_creditAuthCode());
////        payment.setMobiLink(request.getMobiLink());
////        payment.setTid(request.getTid());
////
////        Booking booking = payment.getBooking();
////        List<BookingSeat> bookingSeats = bookingSeatRepository.findByBookingId(booking.getId());
////
////        boolean successful = "00".equals(request.getFpx_debitAuthCode())
////                && "00".equals(request.getFpx_creditAuthCode());
////
////        if (successful) {
////            for (BookingSeat bookingSeat : bookingSeats) {
////                ShowSeat showSeat = showSeatRepository.findByIdForUpdate(bookingSeat.getShowSeat().getId())
////                        .orElseThrow(() -> new IllegalStateException("Show seat not found"));
////
////                if (showSeat.getStatus() != ShowSeatStatus.LOCKED
////                        || !booking.getUser().getId().equals(showSeat.getLockedBy())) {
////                    throw new IllegalStateException(
////                            "Seat lock is no longer owned by this booking; manual payment reconciliation is required");
////                }
////
////                if (showSeat.getLockUntil() == null || !showSeat.getLockUntil().isAfter(LocalDateTime.now())) {
////                    throw new IllegalStateException(
////                            "Seat lock expired before successful payment callback; manual payment reconciliation is required");
////                }
////
////                showSeat.setStatus(ShowSeatStatus.BOOKED);
////                showSeat.setLockedBy(null);
////                showSeat.setLockUntil(null);
////            }
////
////            payment.setStatus(PaymentStatus.SUCCESS);
////            booking.setStatus(BookingStatus.CONFIRMED);
////            paymentRepository.save(payment);
////            return PaymentStatus.SUCCESS;
////        }
////
////        for (BookingSeat bookingSeat : bookingSeats) {
////            ShowSeat showSeat = showSeatRepository.findByIdForUpdate(bookingSeat.getShowSeat().getId())
////                    .orElseThrow(() -> new IllegalStateException("Show seat not found"));
////
////            if (showSeat.getStatus() == ShowSeatStatus.LOCKED
////                    && booking.getUser().getId().equals(showSeat.getLockedBy())) {
////                showSeat.setStatus(ShowSeatStatus.AVAILABLE);
////                showSeat.setLockedBy(null);
////                showSeat.setLockUntil(null);
////            }
////        }
////
////        payment.setStatus(PaymentStatus.FAILED);
////        booking.setStatus(BookingStatus.FAILED);
////        paymentRepository.save(payment);
////        return PaymentStatus.FAILED;
////    }
//
//    @Transactional
//    public PaymentStatus handleIpn(FpxIpnRequest request) {
//
//        // 1. Validate required IPN fields
//        validateBasic(request);
//
//        // 2. Find payment using seller order number
//        Payment payment = paymentRepository
//                .findBySellerOrderNo(request.getFpx_sellerOrderNo())
//                .orElseThrow(() -> new IllegalArgumentException(
//                        "Payment not found for seller order number: "
//                                + request.getFpx_sellerOrderNo()
//                ));
//
//        // 3. Verify Mobi checksum
//        // IMPORTANT:
//        // Do NOT trust the SubMID coming from the IPN.
//        // Always use the configured SubMID.
//        boolean validChecksum = mobiChecksumService.verifyChecksum(
//                request.getFpx_checkSum(),
//                request.getFpx_txnAmount(),
//                request.getFpx_sellerOrderNo(),
//                mobiProperties.getSubMid()
//        );
//
//        if (!validChecksum) {
//            throw new IllegalArgumentException("Invalid FPX checksum");
//        }
//
//        // 4. Handle terminal payment states
//        // Once SUCCESS, a later FAILED IPN must never downgrade it.
//        if (payment.getStatus() == PaymentStatus.SUCCESS) {
//            return PaymentStatus.SUCCESS;
//        }
//
//        if (payment.getStatus() == PaymentStatus.FAILED) {
//            return PaymentStatus.FAILED;
//        }
//
//        if (payment.getStatus() == PaymentStatus.CANCELLED) {
//            return PaymentStatus.CANCELLED;
//        }
//
//        // 5. Verify FPX transaction ID
//        // If we already have a transaction ID, the incoming one
//        // must match it.
//        if (payment.getFpxTxnId() != null
//                && !payment.getFpxTxnId().equals(request.getFpx_fpxTxnId())) {
//
//            throw new IllegalStateException(
//                    "FPX transaction ID mismatch for payment"
//            );
//        }
//
//        // 6. Verify seller order number against booking
//        Booking booking = payment.getBooking();
//
//        if (!request.getFpx_sellerOrderNo()
//                .equals(booking.getSellerOrderNo())) {
//
//            throw new IllegalStateException(
//                    "Seller order number does not match booking"
//            );
//        }
//
//        // 7. Verify transaction amount
//        BigDecimal mobiAmount;
//
//        try {
//            mobiAmount = new BigDecimal(request.getFpx_txnAmount())
//                    .setScale(2);
//        } catch (NumberFormatException e) {
//
//            throw new IllegalArgumentException(
//                    "Invalid transaction amount",
//                    e
//            );
//        }
//
//        if (payment.getAmount()
//                .setScale(2)
//                .compareTo(mobiAmount) != 0) {
//
//            throw new IllegalStateException(
//                    "Payment amount mismatch"
//            );
//        }
//
//        // 8. Verify transaction currency
//        if (request.getFpx_txnCurrency() != null
//                && !"MYR".equalsIgnoreCase(
//                request.getFpx_txnCurrency())) {
//
//            throw new IllegalStateException(
//                    "Invalid transaction currency"
//            );
//        }
//
//        // 9. Update payment transaction information
//        // All validation has passed at this point.
//        payment.setFpxTxnId(request.getFpx_fpxTxnId());
//        payment.setRrn(request.getFpx_fpxTxnId());
//        payment.setTxnId(request.getFpx_sellerExOrderNo());
//        payment.setDebitAuthCode(request.getFpx_debitAuthCode());
//        payment.setCreditAuthCode(request.getFpx_creditAuthCode());
//        payment.setMobiLink(request.getMobiLink());
//        payment.setTid(request.getTid());
//
//        // 10. Get seats belonging to this booking
//        List<BookingSeat> bookingSeats =
//                bookingSeatRepository.findByBookingId(booking.getId());
//
//        // 11. Determine whether Mobi considers the transaction successful
//        boolean successful =
//                "00".equals(request.getFpx_debitAuthCode())
//                        && "00".equals(request.getFpx_creditAuthCode());
//
//        // =========================================================
//        // SUCCESSFUL PAYMENT
//        // =========================================================
//
//        if (successful) {
//
//            for (BookingSeat bookingSeat : bookingSeats) {
//
//                // Lock the ShowSeat row so another transaction
//                // cannot modify it while we are confirming the booking.
//                ShowSeat showSeat = showSeatRepository
//                        .findByIdForUpdate(
//                                bookingSeat.getShowSeat().getId()
//                        )
//                        .orElseThrow(() ->
//                                new IllegalStateException(
//                                        "Show seat not found"
//                                )
//                        );
//
//                // Verify that the seat is still locked
//                // and belongs to this booking's user.
//                if (showSeat.getStatus() != ShowSeatStatus.LOCKED
//                        || !booking.getUser().getId()
//                        .equals(showSeat.getLockedBy())) {
//
//                    throw new PaymentReconciliationRequiredException(
//                            "Payment succeeded but seat lock is no longer "
//                                    + "owned by this booking; reconciliation required"
//                    );
//                }
//
//                // Verify that the seat lock has not expired.
//                if (showSeat.getLockUntil() == null
//                        || !showSeat.getLockUntil()
//                        .isAfter(LocalDateTime.now())) {
//
//                    throw new PaymentReconciliationRequiredException(
//                            "Payment succeeded but seat lock expired; "
//                                    + "reconciliation required"
//                    );
//                }
//
//                // Convert LOCKED → BOOKED
//                showSeat.setStatus(ShowSeatStatus.BOOKED);
//
//                // Remove temporary lock information
//                showSeat.setLockedBy(null);
//                showSeat.setLockUntil(null);
//            }
//
//            // All seats are valid and successfully booked.
//            payment.setStatus(PaymentStatus.SUCCESS);
//            booking.setStatus(BookingStatus.CONFIRMED);
//
//            paymentRepository.save(payment);
//
//            return PaymentStatus.SUCCESS;
//        }
//
//        // =========================================================
//        // FAILED PAYMENT
//        // =========================================================
//
//        for (BookingSeat bookingSeat : bookingSeats) {
//
//            ShowSeat showSeat = showSeatRepository
//                    .findByIdForUpdate(
//                            bookingSeat.getShowSeat().getId()
//                    )
//                    .orElseThrow(() ->
//                            new IllegalStateException(
//                                    "Show seat not found"
//                            )
//                    );
//
//            // Only release the seat if the lock still belongs
//            // to this booking's user.
//            if (showSeat.getStatus() == ShowSeatStatus.LOCKED
//                    && booking.getUser().getId()
//                    .equals(showSeat.getLockedBy())) {
//
//                showSeat.setStatus(ShowSeatStatus.AVAILABLE);
//                showSeat.setLockedBy(null);
//                showSeat.setLockUntil(null);
//            }
//        }
//
//        // Mark payment and booking as failed
//        payment.setStatus(PaymentStatus.FAILED);
//        booking.setStatus(BookingStatus.FAILED);
//
//        paymentRepository.save(payment);
//
//        return PaymentStatus.FAILED;
//    }
//    private void validateBasic(FpxIpnRequest request) {
//        if (request.getFpx_sellerOrderNo() == null || request.getFpx_sellerOrderNo().isBlank()) {
//            throw new IllegalArgumentException("sellerOrderNo is missing");
//        }
//        if (request.getFpx_fpxTxnId() == null || request.getFpx_fpxTxnId().isBlank()) {
//            throw new IllegalArgumentException("FPX transaction ID is missing");
//        }
//        if (request.getFpx_txnAmount() == null || request.getFpx_txnAmount().isBlank()) {
//            throw new IllegalArgumentException("Transaction amount is missing");
//        }
//    }
//}

package com.example.MovieBooking.payment.service;

import com.example.MovieBooking.booking.entity.Booking;
import com.example.MovieBooking.booking.entity.BookingSeat;
import com.example.MovieBooking.booking.enums.BookingStatus;
import com.example.MovieBooking.booking.repository.BookingSeatRepository;
import com.example.MovieBooking.payment.config.MobiProperties;
import com.example.MovieBooking.payment.dto.request.FpxIpnRequest;
import com.example.MovieBooking.payment.entity.Payment;
import com.example.MovieBooking.payment.enums.PaymentStatus;
import com.example.MovieBooking.exception.PaymentReconciliationRequiredException;
import com.example.MovieBooking.payment.repository.PaymentRepository;
import com.example.MovieBooking.showseat.entity.ShowSeat;
import com.example.MovieBooking.showseat.enums.ShowSeatStatus;
import com.example.MovieBooking.showseat.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import com.example.MovieBooking.booking.repository.BookingRepository;
import java.util.ArrayList;
import java.util.Comparator;
@Service
@RequiredArgsConstructor
@Slf4j
public class FpxIpnService {

    private final PaymentRepository paymentRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final MobiChecksumService mobiChecksumService;
    private final MobiProperties mobiProperties;
    private final BookingRepository bookingRepository;
    private final Clock clock;

    @Transactional
    public PaymentStatus handleIpn(FpxIpnRequest request) {

        validateBasic(request);

        Payment payment =
                paymentRepository
                        .findBySellerOrderNo(request.getFpx_sellerOrderNo())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Payment not found for seller order number: "
                                                + request.getFpx_sellerOrderNo()
                                )
                        );

        /*
         * Terminal states.
         *
         * IPN is idempotent. If Mobi sends the same
         * notification again, do nothing.
         */
        if (isTerminal(payment.getStatus())) {
            return payment.getStatus();
        }

        /*
         * Verify checksum BEFORE trusting any transaction data.
         *
         * Disabled for the current mock Mobi/FPX integration.
         */
        // verifyChecksum(request);

        /*
         * Verify that this IPN belongs to this payment.
         */
        validatePaymentIdentity(payment, request);

        /*
         * Verify amount and currency before changing state.
         */
        validateAmount(payment, request);
        validateCurrency(request);

        /*
         * Save gateway transaction information.
         */
        updateGatewayDetails(payment, request);

        /*
         * Lock the Booking row.
         *
         * This synchronizes the IPN flow with the booking
         * expiration flow.
         */
        Booking booking =
                bookingRepository
                        .findByIdForUpdate(
                                payment.getBooking().getId()
                        )
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Booking not found: "
                                                + payment.getBooking().getId()
                                )
                        );

        /*
         * Determine whether the gateway payment was successful.
         */
        boolean successful =
                "00".equals(request.getFpx_debitAuthCode())
                        && "00".equals(request.getFpx_creditAuthCode());

        /*
         * IMPORTANT:
         *
         * The booking may have been expired/cancelled by another
         * transaction before this IPN acquired the Booking lock.
         *
         * Never try to book seats for a booking that is no longer
         * PENDING.
         */
        if (booking.getStatus() != BookingStatus.PENDING) {

            if (successful) {

                return markForReconciliation(
                        payment,
                        booking,
                        "Payment succeeded but booking is no longer PENDING"
                );
            }

            /*
             * Payment failed, and another transaction has already
             * moved the booking out of PENDING.
             *
             * Do not modify the booking state.
             */
            payment.setStatus(PaymentStatus.FAILED);

            paymentRepository.save(payment);

            return PaymentStatus.FAILED;
        }

        List<BookingSeat> bookingSeats =
                bookingSeatRepository.findByBookingId(
                        booking.getId()
                );

        if (!successful) {
            return handleFailedPayment(
                    payment,
                    booking,
                    bookingSeats
            );
        }

        return handleSuccessfulPayment(
                payment,
                booking,
                bookingSeats
        );
    }

    private PaymentStatus handleSuccessfulPayment(
            Payment payment,
            Booking booking,
            List<BookingSeat> bookingSeats
    ) {

        LocalDateTime now = LocalDateTime.now(clock);

        /*
         * Lock seats in deterministic order.
         *
         * This prevents different transactions from acquiring
         * multiple ShowSeat locks in different orders.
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

        /*
         * Keep the actual locked ShowSeat entities.
         *
         * We will reuse these entities when changing
         * LOCKED -> BOOKED instead of querying/locking
         * the same rows a second time.
         */
        List<ShowSeat> lockedShowSeats =
                new ArrayList<>();

        /*
         * First validate ALL seats.
         */
        for (BookingSeat bookingSeat : sortedBookingSeats) {

            Long showSeatId =
                    bookingSeat
                            .getShowSeat()
                            .getId();

            ShowSeat showSeat =
                    showSeatRepository
                            .findByIdForUpdate(showSeatId)
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Show seat not found: "
                                                    + showSeatId
                                    )
                            );

            /*
             * Payment succeeded but the seat is no longer
             * safely owned by this booking.
             *
             * DO NOT mark payment FAILED.
             *
             * The customer may already have paid.
             */
            if (showSeat.getStatus() != ShowSeatStatus.LOCKED
                    || !booking.getUser().getId()
                    .equals(showSeat.getLockedBy())) {

                return markForReconciliation(
                        payment,
                        booking,
                        "Seat is no longer locked by the booking"
                );
            }

            /*
             * Seat lock expired before successful payment IPN
             * could safely confirm the booking.
             */
            if (showSeat.getLockUntil() == null
                    || !showSeat.getLockUntil().isAfter(now)) {

                return markForReconciliation(
                        payment,
                        booking,
                        "Seat lock expired before successful payment IPN"
                );
            }

            lockedShowSeats.add(showSeat);
        }

        /*
         * All seats are valid and locked.
         *
         * Now convert LOCKED -> BOOKED.
         */
        for (ShowSeat showSeat : lockedShowSeats) {

            showSeat.setStatus(
                    ShowSeatStatus.BOOKED
            );

            showSeat.setLockedBy(null);
            showSeat.setLockUntil(null);
        }

        /*
         * Confirm payment and booking atomically
         * inside the current transaction.
         */
        payment.setStatus(
                PaymentStatus.SUCCESS
        );

        booking.setStatus(
                BookingStatus.CONFIRMED
        );

        paymentRepository.save(payment);

        log.info(
                "FPX payment confirmed successfully. paymentId={}, bookingId={}, sellerOrderNo={}, fpxTxnId={}",
                payment.getId(),
                booking.getId(),
                payment.getSellerOrderNo(),
                payment.getFpxTxnId()
        );

        return PaymentStatus.SUCCESS;
    }

//
//    private PaymentStatus handleFailedPayment(
//            Payment payment,
//            Booking booking,
//            List<BookingSeat> bookingSeats
//    ) {
//
//        /*
//         * Release seats only if they are still owned
//         * by this booking.
//         */
//        for (BookingSeat bookingSeat : bookingSeats) {
//
//            ShowSeat showSeat =
//                    showSeatRepository
//                            .findByIdForUpdate(
//                                    bookingSeat.getShowSeat().getId()
//                            )
//                            .orElseThrow(() ->
//                                    new IllegalStateException(
//                                            "Show seat not found"
//                                    )
//                            );
//
//            if (showSeat.getStatus() == ShowSeatStatus.LOCKED
//                    && booking.getUser().getId()
//                    .equals(showSeat.getLockedBy())) {
//
//                showSeat.setStatus(ShowSeatStatus.AVAILABLE);
//                showSeat.setLockedBy(null);
//                showSeat.setLockUntil(null);
//            }
//        }
//
//        payment.setStatus(PaymentStatus.FAILED);
//        booking.setStatus(BookingStatus.FAILED);
//
//        paymentRepository.save(payment);
//
//        log.info(
//                "FPX payment failed. paymentId={}, bookingId={}, sellerOrderNo={}, fpxTxnId={}",
//                payment.getId(),
//                booking.getId(),
//                payment.getSellerOrderNo(),
//                payment.getFpxTxnId()
//        );
//
//        return PaymentStatus.FAILED;
//    }

    private PaymentStatus handleFailedPayment(
            Payment payment,
            Booking booking,
            List<BookingSeat> bookingSeats
    ) {

        /*
         * Always lock seats in deterministic order.
         */
        List<BookingSeat> sortedBookingSeats =
                bookingSeats.stream()
                        .sorted(
                                java.util.Comparator.comparing(
                                        bookingSeat ->
                                                bookingSeat
                                                        .getShowSeat()
                                                        .getId()
                                )
                        )
                        .toList();

        /*
         * Release seats only if they are still owned
         * by this booking.
         */
        for (BookingSeat bookingSeat : sortedBookingSeats) {

            Long showSeatId =
                    bookingSeat.getShowSeat().getId();

            ShowSeat showSeat =
                    showSeatRepository
                            .findByIdForUpdate(showSeatId)
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Show seat not found: "
                                                    + showSeatId
                                    )
                            );

            if (showSeat.getStatus()
                    == ShowSeatStatus.LOCKED
                    && booking.getUser().getId()
                    .equals(showSeat.getLockedBy())) {

                showSeat.setStatus(
                        ShowSeatStatus.AVAILABLE
                );

                showSeat.setLockedBy(null);
                showSeat.setLockUntil(null);
            }
        }

        /*
         * Mark payment and booking as failed.
         */
        payment.setStatus(
                PaymentStatus.FAILED
        );

        booking.setStatus(
                BookingStatus.FAILED
        );

        paymentRepository.save(payment);

        log.info(
                "FPX payment failed. paymentId={}, bookingId={}, sellerOrderNo={}, fpxTxnId={}",
                payment.getId(),
                booking.getId(),
                payment.getSellerOrderNo(),
                payment.getFpxTxnId()
        );

        return PaymentStatus.FAILED;
    }
    private PaymentStatus markForReconciliation(
            Payment payment,
            Booking booking,
            String reason
    ) {

        payment.setStatus(
                PaymentStatus.RECONCILIATION_REQUIRED
        );

        booking.setStatus(
                BookingStatus.PAYMENT_RECEIVED_PENDING_BOOKING
        );

        paymentRepository.save(payment);

        log.error(
                "PAYMENT RECONCILIATION REQUIRED. paymentId={}, bookingId={}, sellerOrderNo={}, fpxTxnId={}, reason={}",
                payment.getId(),
                booking.getId(),
                payment.getSellerOrderNo(),
                payment.getFpxTxnId(),
                reason
        );

        return PaymentStatus.RECONCILIATION_REQUIRED;
    }

    private void verifyChecksum(FpxIpnRequest request) {

        boolean valid =
                mobiChecksumService.verifyChecksum(
                        request.getFpx_checkSum(),
                        request.getFpx_txnAmount(),
                        request.getFpx_sellerOrderNo(),
                        mobiProperties.getSubMid()
                );

        if (!valid) {
            throw new IllegalArgumentException(
                    "Invalid FPX checksum"
            );
        }
    }

    private void validatePaymentIdentity(
            Payment payment,
            FpxIpnRequest request
    ) {

        if (!payment.getSellerOrderNo()
                .equals(request.getFpx_sellerOrderNo())) {

            throw new IllegalStateException(
                    "Seller order number mismatch"
            );
        }

        if (payment.getBooking() == null) {
            throw new IllegalStateException(
                    "Payment has no booking"
            );
        }

        /*
         * If a transaction ID was already recorded,
         * a different transaction must not overwrite it.
         */
        if (payment.getFpxTxnId() != null
                && !payment.getFpxTxnId()
                .equals(request.getFpx_fpxTxnId())) {

            throw new IllegalStateException(
                    "FPX transaction ID mismatch"
            );
        }
    }

    private void validateAmount(
            Payment payment,
            FpxIpnRequest request
    ) {

        BigDecimal mobiAmount;

        try {
            mobiAmount =
                    new BigDecimal(
                            request.getFpx_txnAmount()
                    ).setScale(2);
        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Invalid transaction amount",
                    e
            );
        }

        if (payment.getAmount()
                .setScale(2)
                .compareTo(mobiAmount) != 0) {

            throw new IllegalStateException(
                    "Payment amount mismatch"
            );
        }
    }

    private void validateCurrency(
            FpxIpnRequest request
    ) {

        if (request.getFpx_txnCurrency() == null
                || !"MYR".equalsIgnoreCase(
                request.getFpx_txnCurrency()
        )) {

            throw new IllegalStateException(
                    "Invalid transaction currency"
            );
        }
    }

    private void updateGatewayDetails(
            Payment payment,
            FpxIpnRequest request
    ) {

        payment.setFpxTxnId(
                request.getFpx_fpxTxnId()
        );

        payment.setRrn(
                request.getFpx_fpxTxnId()
        );

        payment.setTxnId(
                request.getFpx_sellerExOrderNo()
        );

        payment.setDebitAuthCode(
                request.getFpx_debitAuthCode()
        );

        payment.setCreditAuthCode(
                request.getFpx_creditAuthCode()
        );

        payment.setMobiLink(
                request.getMobiLink()
        );

        payment.setTid(
                request.getTid()
        );
    }

    private boolean isTerminal(
            PaymentStatus status
    ) {

        return status == PaymentStatus.SUCCESS
                || status == PaymentStatus.FAILED
                || status == PaymentStatus.CANCELLED
                || status == PaymentStatus.RECONCILIATION_REQUIRED
                || status == PaymentStatus.REFUNDED;
    }

    private void validateBasic(
            FpxIpnRequest request
    ) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "IPN request is missing"
            );
        }

        if (request.getFpx_sellerOrderNo() == null
                || request.getFpx_sellerOrderNo().isBlank()) {

            throw new IllegalArgumentException(
                    "sellerOrderNo is missing"
            );
        }

        if (request.getFpx_fpxTxnId() == null
                || request.getFpx_fpxTxnId().isBlank()) {

            throw new IllegalArgumentException(
                    "FPX transaction ID is missing"
            );
        }

        if (request.getFpx_txnAmount() == null
                || request.getFpx_txnAmount().isBlank()) {

            throw new IllegalArgumentException(
                    "Transaction amount is missing"
            );
        }
    }
}
