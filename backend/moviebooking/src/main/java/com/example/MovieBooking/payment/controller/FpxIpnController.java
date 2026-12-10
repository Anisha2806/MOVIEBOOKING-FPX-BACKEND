//
//package com.example.MovieBooking.payment.controller;
//
//import com.example.MovieBooking.payment.dto.request.FpxIpnRequest;
//import com.example.MovieBooking.payment.service.FpxIpnService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import tools.jackson.databind.json.JsonMapper;
//
//@RestController
//@RequestMapping("/payments/fpx")
//@RequiredArgsConstructor
//@Slf4j
//public class FpxIpnController {
//
//    private final FpxIpnService fpxIpnService;
//    private final JsonMapper objectMapper;
//
//    @RequestMapping(value = "/ipn", method = {RequestMethod.GET, RequestMethod.POST})
//
//    public ResponseEntity<String> handleIpn(@RequestParam("callBack") String callBack) {
//        try {
//            FpxIpnRequest request = objectMapper.readValue(callBack, FpxIpnRequest.class);
//            fpxIpnService.handleIpn(request);
//            return ResponseEntity.ok("{\"responseCode\":200,\"responseMessage\":\"Successful\"}");
//        } catch (Exception e) {
//            log.error("Error while processing FPX IPN", e);
//            // Keep the gateway-facing acknowledgement contract from the original integration.
//            return ResponseEntity.ok("{\"responseCode\":200,\"responseMessage\":\"Successful\"}");
//        }
//    }
//}

package com.example.MovieBooking.payment.controller;

import com.example.MovieBooking.payment.dto.request.FpxIpnRequest;
import com.example.MovieBooking.payment.service.FpxIpnService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/payments/fpx")
@RequiredArgsConstructor
@Slf4j
public class FpxIpnController {

    private final FpxIpnService fpxIpnService;
    private final JsonMapper objectMapper;

    @RequestMapping(
            value = "/ipn",
            method = {RequestMethod.GET, RequestMethod.POST}
    )
    public ResponseEntity<String> handleIpn(
            @RequestParam("callBack") String callBack) {

        log.info("========== FPX IPN RECEIVED ==========");

        try {
            // Convert Mobi callback JSON into DTO
            FpxIpnRequest request =
                    objectMapper.readValue(callBack, FpxIpnRequest.class);

            // Log useful non-sensitive information
            log.info("sellerOrderNo : {}", request.getFpx_sellerOrderNo());
            log.info("txnId         : {}", request.getFpx_fpxTxnId());
            log.info("amount        : {}", request.getFpx_txnAmount());

            // Process IPN
            fpxIpnService.handleIpn(request);

            log.info("FPX IPN processed successfully");
            log.info("======================================");

            return ResponseEntity.ok(
                    "{\"responseCode\":200,\"responseMessage\":\"Successful\"}"
            );

        } catch (Exception e) {

            log.error("Error while processing FPX IPN", e);

            log.info("======================================");

            /*
             * Keep the gateway-facing acknowledgement contract.
             *
             * IMPORTANT:
             * Even when internal processing fails, Mobi receives
             * HTTP 200 + responseCode 200.
             */
            return ResponseEntity.ok(
                    "{\"responseCode\":200,\"responseMessage\":\"Successful\"}"
            );
        }
    }
}
