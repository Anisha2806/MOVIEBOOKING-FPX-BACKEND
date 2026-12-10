package com.example.MovieBooking.payment.dto.mobi;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MobiFpxStatusResponse(

        @JsonProperty("responseCode")
        String responseCode,

        @JsonProperty("responseMessage")
        String responseMessage,

        @JsonProperty("responseDescription")
        String responseDescription,

        @JsonProperty("responseData")
        ResponseData responseData

) {

    public record ResponseData(

            @JsonProperty("forSettlement")
            TransactionData forSettlement

    ) {
    }


    public record TransactionData(

            @JsonProperty("trxId")
            String trxId,

            @JsonProperty("mid")
            String mid,

            @JsonProperty("tid")
            String tid,

            @JsonProperty("status")
            String status,

            @JsonProperty("date")
            String date,

            @JsonProperty("time")
            String time,

            @JsonProperty("stan")
            String stan,

            @JsonProperty("rrn")
            String rrn,

            @JsonProperty("latitude")
            String latitude,

            @JsonProperty("longitude")
            String longitude,

            @JsonProperty("amount")
            String amount,

            @JsonProperty("invoiceId")
            String invoiceId,

            @JsonProperty("txnId")
            String txnId,

            @JsonProperty("txnType")
            String txnType,

            @JsonProperty("hostType")
            String hostType,

            @JsonProperty("aidResponse")
            String aidResponse

    ) {
    }
}