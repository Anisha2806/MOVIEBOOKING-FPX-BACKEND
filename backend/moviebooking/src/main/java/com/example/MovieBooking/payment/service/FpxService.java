package com.example.MovieBooking.payment.service;

import com.example.MovieBooking.booking.entity.Booking;
import com.example.MovieBooking.booking.enums.BookingStatus;
import com.example.MovieBooking.booking.repository.BookingRepository;
import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.payment.client.MobiFpxClient;
import com.example.MovieBooking.payment.config.MobiProperties;
import com.example.MovieBooking.payment.dto.mobi.MobiFpxBankResponse;
import com.example.MovieBooking.payment.dto.mobi.MobiFpxStatusResponse;
import com.example.MovieBooking.payment.dto.request.InitiateFpxPaymentRequest;
import com.example.MovieBooking.payment.dto.response.InitiateFpxPaymentResponse;
import com.example.MovieBooking.payment.entity.Payment;
import com.example.MovieBooking.payment.enums.PaymentStatus;
import com.example.MovieBooking.payment.repository.PaymentRepository;
import com.example.MovieBooking.showseat.entity.ShowSeat;
import com.example.MovieBooking.showseat.enums.ShowSeatStatus;
import com.example.MovieBooking.booking.repository.BookingSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FpxService {

    private final MobiFpxClient mobiFpxClient;
    private final MobiProperties mobiProperties;
    private final MobiChecksumService mobiChecksumService;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final BookingSeatRepository bookingSeatRepository;

    private final Clock clock;

    public MobiFpxBankResponse getAvailableBanks() {
        return mobiFpxClient.getAvailableBanks();
    }

    public MobiFpxStatusResponse checkTransactionStatus(String sellerOrderNo) {
        if (sellerOrderNo == null || sellerOrderNo.isBlank()) {
            throw new IllegalArgumentException("search key is required");
        }
        return mobiFpxClient.checkTransactionStatus(sellerOrderNo);
    }

    public String generateChecksum(String amount, String sellerOrderNo) {
        return mobiChecksumService.generateChecksum(amount, sellerOrderNo, mobiProperties.getSubMid());
    }

    public String getSubMid() { return mobiProperties.getSubMid(); }
    public String getMid() { return mobiProperties.getMid(); }
    public String getTid() { return mobiProperties.getTid(); }


//    @Transactional
//    public InitiateFpxPaymentResponse initiatePayment(
//            Long userId,
//            InitiateFpxPaymentRequest request
//    ) {
//        Booking booking = bookingRepository.findById(request.bookingId())
//                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
//
//        if (!booking.getUser().getId().equals(userId)) {
//            throw new ResourceConflictException("You are not allowed to pay for this booking");
//        }
//
//        if (booking.getStatus() != BookingStatus.PENDING) {
//            throw new ResourceConflictException("Booking is not available for payment");
//        }
//
//        if (booking.getSellerOrderNo() == null || booking.getSellerOrderNo().isBlank()) {
//            throw new IllegalStateException("Booking seller order number is missing");
//        }
//
//        var bookingSeats = bookingSeatRepository.findByBookingId(booking.getId());
//        LocalDateTime now = LocalDateTime.now();
//        for (var bookingSeat : bookingSeats) {
//            ShowSeat showSeat = bookingSeat.getShowSeat();
//            if (showSeat.getStatus() != ShowSeatStatus.LOCKED
//                    || !userId.equals(showSeat.getLockedBy())
//                    || showSeat.getLockUntil() == null
//                    || !showSeat.getLockUntil().isAfter(now)) {
//                throw new ResourceConflictException(
//                        "One or more seats are no longer locked for this booking"
//                );
//            }
//        }
//
//        Payment existing = paymentRepository.findByBookingId(booking.getId()).orElse(null);
//        if (existing != null) {
//            if (existing.getStatus() == PaymentStatus.PENDING) {
//                return buildPaymentResponse(existing, booking, request);
//            }
//            throw new ResourceConflictException("Payment already exists for this booking");
//        }
//
//        BigDecimal amountValue = booking.getTotalAmount().setScale(2);
//        String amount = amountValue.toPlainString();
//        String sellerOrderNo = booking.getSellerOrderNo();
//        String bank = request.bank() == null || request.bank().isBlank()
//                ? mobiProperties.getBank()
//                : request.bank();
//        String bankType = request.bankType() == null || request.bankType().isBlank()
//                ? mobiProperties.getBankType()
//                : request.bankType();
//        String buyerName = request.buyerName() == null || request.buyerName().isBlank()
//                ? booking.getUser().getFirstName() + " " + booking.getUser().getLastName()
//                : request.buyerName();
//        String email = request.email() == null || request.email().isBlank()
//                ? booking.getUser().getEmail()
//                : request.email();
//
//        Payment payment = Payment.builder()
//                .booking(booking)
//                .amount(amountValue)
//                .sellerOrderNo(sellerOrderNo)
//                .status(PaymentStatus.PENDING)
//                .bankCode(bank)
//                .tid(mobiProperties.getTid())
//                .build();
//
//        paymentRepository.save(payment);
//        booking.setStatus(BookingStatus.PENDING);
//
//        return new InitiateFpxPaymentResponse(
//                mobiProperties.getDepositUrl(),
//                amount,
//                sellerOrderNo,
//                bankType,
//                mobiProperties.getMid(),
//                buyerName,
//                mobiProperties.getTid(),
//                mobiProperties.getMerchantName(),
//                bank,
//                mobiProperties.getService(),
//                email,
//                mobiProperties.getSubMid(),
//                mobiChecksumService.generateChecksum(amount, sellerOrderNo, mobiProperties.getSubMid())
//        );
//    }


    @Transactional
    public InitiateFpxPaymentResponse initiatePayment(
            Long userId,
            InitiateFpxPaymentRequest request
    ) {

        /*
         * Lock the Booking row.
         *
         * This prevents two concurrent payment-initiation requests
         * for the same booking from creating two Payment records.
         */
        Booking booking =
                bookingRepository
                        .findByIdForUpdate(request.bookingId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Booking not found"
                                )
                        );

        if (!booking.getUser().getId().equals(userId)) {
            throw new ResourceConflictException(
                    "You are not allowed to pay for this booking"
            );
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ResourceConflictException(
                    "Booking is not available for payment"
            );
        }

        if (booking.getSellerOrderNo() == null
                || booking.getSellerOrderNo().isBlank()) {

            throw new IllegalStateException(
                    "Booking seller order number is missing"
            );
        }

        var bookingSeats =
                bookingSeatRepository.findByBookingId(
                        booking.getId()
                );

        LocalDateTime now = LocalDateTime.now(clock);

        for (var bookingSeat : bookingSeats) {

            ShowSeat showSeat =
                    bookingSeat.getShowSeat();

            if (showSeat.getStatus() != ShowSeatStatus.LOCKED
                    || !userId.equals(showSeat.getLockedBy())
                    || showSeat.getLockUntil() == null
                    || !showSeat.getLockUntil().isAfter(now)) {

                throw new ResourceConflictException(
                        "One or more seats are no longer locked for this booking"
                );
            }
        }

        /*
         * Because the Booking row is locked, another concurrent
         * initiatePayment() request for this same booking cannot
         * reach this point until this transaction completes.
         *
         * Therefore, this check is now safe.
         */
        Payment existing =
                paymentRepository
                        .findByBookingId(booking.getId())
                        .orElse(null);

        if (existing != null) {

            if (existing.getStatus() == PaymentStatus.PENDING) {

                return buildPaymentResponse(
                        existing,
                        booking,
                        request
                );
            }

            throw new ResourceConflictException(
                    "Payment already exists for this booking"
            );
        }

        BigDecimal amountValue =
                booking.getTotalAmount().setScale(2);

        String amount =
                amountValue.toPlainString();

        String sellerOrderNo =
                booking.getSellerOrderNo();

        String bank =
                request.bank() == null
                        || request.bank().isBlank()
                        ? mobiProperties.getBank()
                        : request.bank();

        String bankType =
                request.bankType() == null
                        || request.bankType().isBlank()
                        ? mobiProperties.getBankType()
                        : request.bankType();

        String buyerName =
                request.buyerName() == null
                        || request.buyerName().isBlank()
                        ? booking.getUser().getFirstName()
                        + " "
                        + booking.getUser().getLastName()
                        : request.buyerName();

        String email =
                request.email() == null
                        || request.email().isBlank()
                        ? booking.getUser().getEmail()
                        : request.email();

        Payment payment =
                Payment.builder()
                        .booking(booking)
                        .amount(amountValue)
                        .sellerOrderNo(sellerOrderNo)
                        .status(PaymentStatus.PENDING)
                        .bankCode(bank)
                        .tid(mobiProperties.getTid())
                        .build();

        paymentRepository.save(payment);

        /*
         * Booking is already PENDING, so this assignment is
         * technically redundant. It can remain harmlessly.
         */
        booking.setStatus(BookingStatus.PENDING);

        return new InitiateFpxPaymentResponse(
                mobiProperties.getDepositUrl(),
                amount,
                sellerOrderNo,
                bankType,
                mobiProperties.getMid(),
                buyerName,
                mobiProperties.getTid(),
                mobiProperties.getMerchantName(),
                bank,
                mobiProperties.getService(),
                email,
                mobiProperties.getSubMid(),
                mobiChecksumService.generateChecksum(
                        amount,
                        sellerOrderNo,
                        mobiProperties.getSubMid()
                )
        );
    }
    private InitiateFpxPaymentResponse buildPaymentResponse(
            Payment payment,
            Booking booking,
            InitiateFpxPaymentRequest request
    ) {
        String amount = payment.getAmount().setScale(2).toPlainString();
        String bank = payment.getBankCode() == null || payment.getBankCode().isBlank()
                ? mobiProperties.getBank() : payment.getBankCode();
        String bankType = request.bankType() == null || request.bankType().isBlank()
                ? mobiProperties.getBankType() : request.bankType();
        String buyerName = request.buyerName() == null || request.buyerName().isBlank()
                ? booking.getUser().getFirstName() + " " + booking.getUser().getLastName() : request.buyerName();
        String email = request.email() == null || request.email().isBlank()
                ? booking.getUser().getEmail() : request.email();

        return new InitiateFpxPaymentResponse(
                mobiProperties.getPaymentUrl(), amount, payment.getSellerOrderNo(), bankType,
                mobiProperties.getMid(), buyerName, mobiProperties.getTid(),
                mobiProperties.getMerchantName(), bank, mobiProperties.getService(), email,
                mobiProperties.getSubMid(), mobiChecksumService.generateChecksum(
                amount, payment.getSellerOrderNo(), mobiProperties.getSubMid())
        );
    }

    @Transactional
    public String createMobiPaymentForm(String sellerOrderNo) {
        Payment payment = paymentRepository.findBySellerOrderNo(sellerOrderNo)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found for seller order number: " + sellerOrderNo));

        Booking booking = payment.getBooking();
        String amount = payment.getAmount().setScale(2).toPlainString();
        String buyerName = booking.getUser().getFirstName() + " " + booking.getUser().getLastName();
        String email = booking.getUser().getEmail();
        String checkSum = mobiChecksumService.generateChecksum(
                amount, payment.getSellerOrderNo(), mobiProperties.getSubMid());

        return """
                <!DOCTYPE html>
                <html><head><title>Redirecting to Mobi FPX</title></head>
                <body onload="document.getElementById('mobiForm').submit()">
                <p>Redirecting to Mobi FPX...</p>
                <form id="mobiForm" method="POST" action="%s">
                  <input type="hidden" name="amount" value="%s"/>
                  <input type="hidden" name="redirectUrl" value="%s"/>
                  <input type="hidden" name="sellerOrderNo" value="%s"/>
                  <input type="hidden" name="bankType" value="%s"/>
                  <input type="hidden" name="mid" value="%s"/>
                  <input type="hidden" name="buyerName" value="%s"/>
                  <input type="hidden" name="tid" value="%s"/>
                  <input type="hidden" name="merchantName" value="%s"/>
                  <input type="hidden" name="bank" value="%s"/>
                  <input type="hidden" name="service" value="%s"/>
                  <input type="hidden" name="email" value="%s"/>
                  <input type="hidden" name="subMID" value="%s"/>
                  <input type="hidden" name="checkSum" value="%s"/>
                </form></body></html>
                """.formatted(
                escape(mobiProperties.getDepositUrl()), escape(amount), escape(mobiProperties.getRedirectUrl()),
                escape(payment.getSellerOrderNo()), escape(mobiProperties.getBankType()), escape(mobiProperties.getMid()),
                escape(buyerName), escape(mobiProperties.getTid()), escape(mobiProperties.getMerchantName()),
                escape(payment.getBankCode() == null ? mobiProperties.getBank() : payment.getBankCode()),
                escape(mobiProperties.getService()), escape(email), escape(mobiProperties.getSubMid()), escape(checkSum)
        );
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("\"", "&quot;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
