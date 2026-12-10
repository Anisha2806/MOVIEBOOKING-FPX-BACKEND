package com.example.MovieBooking.payment.dto.mobi;

import lombok.Builder;

@Builder
public record MobiFpxDepositRequest(

        String amount,
        String redirectUrl,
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