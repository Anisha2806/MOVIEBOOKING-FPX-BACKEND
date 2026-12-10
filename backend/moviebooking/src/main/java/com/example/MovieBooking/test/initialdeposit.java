package com.example.MovieBooking.test;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class initialdeposit {

    private final RestClient restClient = RestClient.create();

    @GetMapping(value = "/test-fpx", produces = MediaType.TEXT_HTML_VALUE)
    public String testFpx() {

        String response = restClient.post()
                .uri("https://m-uat.gomobi.io/payment/DirectToFPX.aspx")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("""
                        amount=5.00&
                        redirectUrl=www.google.com&
                        sellerOrderNo=MOVIE-d01f6a23-fcf2-4bf9-8870-80ff3bed9f00&
                        bankType=01&
                        mid=FPX000000054555&
                        buyerName=USER001&
                        tid=27965678&
                        merchantName=MOBI DEMO&
                        bank=TEST0021&
                        service=FULL_LIST&
                        email=mobi@gmail.com&
                        subMID=201100000012450&
                        checkSum=Encrypted Message
                        """.replaceAll("\\s+", ""))
                .retrieve()
                .body(String.class);

        return response;
    }
}