package com.example.MovieBooking.fpx_payment.controller;


import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments/mobi")
@Slf4j



    public class MobiDepositRedirectController {

        @RequestMapping(
                value = "/redirect",
                method = {RequestMethod.GET, RequestMethod.POST}
        )
        public ResponseEntity<String> handleRedirect(
                @RequestParam Map<String, String> params) {

            log.info("========== MOBI CALLBACK ==========");

            params.forEach((key, value) ->
                    log.info("Mobi callback: {} = {}", key, value)
            );

            log.info("===================================");

            return ResponseEntity.ok("Payment response received");
        }
    }



