package com.example.MovieBooking.payment.service;

import com.example.MovieBooking.payment.dto.request.FpxCallbackRequest;
import com.example.MovieBooking.payment.entity.Payment;
import com.example.MovieBooking.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FpxCallbackService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public void handleCallback(FpxCallbackRequest request) {

        log.info(
                "Received FPX redirect callback: sellerOrderNo={}, fpxTxnId={}, debitAuthCode={}, creditAuthCode={}",
                request.getFpx_sellerOrderNo(),
                request.getFpx_fpxTxnId(),
                request.getFpx_debitAuthCode(),
                request.getFpx_creditAuthCode()
        );

     
        // 1. BASIC VALIDATION
     

        if (request.getFpx_sellerOrderNo() == null
                || request.getFpx_sellerOrderNo().isBlank()) {

            throw new IllegalArgumentException(
                    "Seller order number is missing"
            );
        }

        if (request.getFpx_fpxTxnId() == null
                || request.getFpx_fpxTxnId().isBlank()) {

            throw new IllegalArgumentException(
                    "FPX transaction ID is missing"
            );
        }

     
        // 2. FIND PAYMENT
     

        Payment payment =
                paymentRepository
                        .findBySellerOrderNo(
                                request.getFpx_sellerOrderNo()
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Payment not found for seller order number: "
                                                + request.getFpx_sellerOrderNo()
                                )
                        );

     
        // 3. SAVE FPX TRANSACTION INFORMATION
     

        payment.setFpxTxnId(
                request.getFpx_fpxTxnId()
        );

        payment.setRrn(
                request.getFpx_fpxTxnId()
        );

        payment.setTxnId(
                request.getFpx_fpxTxnId()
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

     
        // 4. DO NOT CHANGE PAYMENT OR BOOKING STATUS
     

        /*
         * IMPORTANT:
         *
         * The redirect callback is NOT the authoritative
         * payment confirmation.
         *
         * Mobi recommends using IPN for reliable transaction
         * validation.
         *
         * Therefore this callback must NOT:
         *
         * Payment  -> SUCCESS
         * Payment  -> FAILED
         * Booking  -> CONFIRMED
         * Booking  -> FAILED
         * Seats    -> BOOKED
         * Seats    -> AVAILABLE
         *
         * Those operations are handled ONLY by FpxIpnService.
         */

        paymentRepository.save(payment);

        log.info(
                "FPX redirect callback saved. Waiting for IPN confirmation: paymentId={}, bookingId={}, sellerOrderNo={}, fpxTxnId={}, debitAuthCode={}, creditAuthCode={}",
                payment.getId(),
                payment.getBooking().getId(),
                payment.getSellerOrderNo(),
                payment.getFpxTxnId(),
                payment.getDebitAuthCode(),
                payment.getCreditAuthCode()
        );
    }
}