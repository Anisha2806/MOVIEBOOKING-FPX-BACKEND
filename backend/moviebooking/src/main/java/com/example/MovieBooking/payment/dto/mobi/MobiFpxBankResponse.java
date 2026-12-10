package com.example.MovieBooking.payment.dto.mobi;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record MobiFpxBankResponse(

        @JsonProperty("responseCode")
        String responseCode,

        @JsonProperty("responseMessage")
        String responseMessage,

        @JsonProperty("responseDescription")
        String responseDescription,

        @JsonProperty("responseDataB2C")
        ResponseData responseDataB2C
) {

    public record ResponseData(

            @JsonProperty("bankList")
            List<Bank> bankList
    ) {
    }

    public record Bank(

            @JsonProperty("ddbankCode")
            String ddbankCode,

            @JsonProperty("ID")
            Integer id,

            @JsonProperty("BankCode")
            String bankCode,

            @JsonProperty("BankName")
            String bankName,

            @JsonProperty("BankDisplayName")
            String bankDisplayName,

            @JsonProperty("Logo")
            String logo,

            @JsonProperty("DDBankCode")
            String ddBankCode,

            @JsonProperty("LastUpdatedOn")
            String lastUpdatedOn,

            @JsonProperty("Active")
            String active
    ) {
    }
}