package com.example.MovieBooking.payment.dto.mobi;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MobiFpxStatusRequest(

        @JsonProperty("service")
        String service,

        @JsonProperty("motoApiKey")
        String motoApiKey,

        @JsonProperty("loginId")
        String loginId,

        @JsonProperty("trxType")
        String trxType,

        @JsonProperty("searchKey")
        String searchKey

) {
}