

package com.example.MovieBooking.payment.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "mobi.fpx")
public class MobiProperties {

    private String baseUrl;
    private String depositUrl;
    // AES-CBC checksum credentials provided by Mobi
    private String param1;
    private String param2;


    //we are adding merchant value for initial deposit
    private String mid;
    private String tid;
    //private String subMID;
    private String subMid;
    private String merchantName;
    private String email;
    private String redirectUrl; // it will contain the callback url /payments/fpx/callback

    private String motoApiKey="a777f02ed34fd886eb6d49e60d9c9120";
    private String loginId="maple2022link";
    private String statusUrl="https://m-uat.gomobi.io/payment/mobiapr19/mobi_jsonservice";
           // "https://pay.gomobi.io/payment/mobiapr19/mobi_jsonservice";

    private String BankType="01";
    private String Bank="TEST0021";
    private String Service="FULL_LIST";
    private String PaymentUrl="https://m-uat.gomobi.io/payment/DirectToFPX.aspx";
            //"https://services.gomobi.io/payment/DirectToFPX.aspx";
}