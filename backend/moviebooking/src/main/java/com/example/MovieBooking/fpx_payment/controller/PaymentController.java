package com.example.MovieBooking.fpx_payment.controller;

import com.example.MovieBooking.fpx_payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//this returns html response from payment.asp
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
//@SecurityRequirement(name = "Bearer Authentication")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping(
            value = "/{bookingId}/initialize"
    )
    //@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")

    public ResponseEntity<String> initializePayment(
            @PathVariable Long bookingId
    ) {

        String response =
                paymentService.initializePayment(
                        bookingId
                );

        return ResponseEntity.ok(response);
    }}
