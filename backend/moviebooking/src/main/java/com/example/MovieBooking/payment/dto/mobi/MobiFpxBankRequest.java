package com.example.MovieBooking.payment.dto.mobi;

public record MobiFpxBankRequest(

        //the below String service represents {
        //    "Service": "FULL_LIST"
        //}
        String Service
) {
}
