//package com.example.MovieBooking.fpx_payment.controller;
//
//
//
//import com.example.MovieBooking.fpx_payment.service.LogeshService;
//import com.example.MovieBooking.payment.dto.mobi.MobiFpxDepositRequest;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/payment/mobi")
//@RequiredArgsConstructor
//public class LogeshController {
//
//    private final LogeshService mobiDepositService;
//
//    @PostMapping(
//            value = "/deposit",
//            consumes = MediaType.APPLICATION_JSON_VALUE,
//            produces = MediaType.TEXT_HTML_VALUE
//    )
//    public String createDeposit(
//            @RequestBody MobiFpxDepositRequest request) {
//
//        MobiFpxDepositRequest depositRequest =
//                mobiDepositService.createDepositRequest(
//                        request.amount(),
//                        request.sellerOrderNo(),
//                        request.buyerName(),
//                        request.email()
//                );
//
//        return mobiDepositService.buildAutoSubmitForm(depositRequest);
//    }
//}
