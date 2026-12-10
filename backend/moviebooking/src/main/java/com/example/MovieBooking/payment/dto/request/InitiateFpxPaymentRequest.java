package com.example.MovieBooking.payment.dto.request;

public record InitiateFpxPaymentRequest(

        Long bookingId,

        String bankType,

        String bank,

        String buyerName,

        String email

) {
}