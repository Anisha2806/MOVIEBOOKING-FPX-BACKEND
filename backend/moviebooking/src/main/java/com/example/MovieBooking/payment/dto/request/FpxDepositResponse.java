package com.example.MovieBooking.payment.dto.request;

public record FpxDepositResponse(

        String depositUrl,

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