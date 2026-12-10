package com.example.MovieBooking.payment.dto.response;

public record InitiateFpxPaymentResponse(

        String paymentUrl,

        String amount,

        String sellerOrderNo,

        String bankType,

        String mid,

        String buyerName,

        String tid,

        String merchantName,

        String bank,

        String service,

        String email,

        String subMID,

        String checkSum

) {
}