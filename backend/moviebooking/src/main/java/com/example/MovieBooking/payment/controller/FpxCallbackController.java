
package com.example.MovieBooking.payment.controller;

import com.example.MovieBooking.payment.dto.request.FpxCallbackRequest;
import com.example.MovieBooking.payment.service.FpxCallbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments/fpx")
@RequiredArgsConstructor
public class FpxCallbackController {

    private final FpxCallbackService fpxCallbackService;

    @RequestMapping(value = "/callback", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<String> handleCallback(@ModelAttribute FpxCallbackRequest request) {
        fpxCallbackService.handleCallback(request);
        return ResponseEntity.ok("Payment callback received successfully");
    }
}
