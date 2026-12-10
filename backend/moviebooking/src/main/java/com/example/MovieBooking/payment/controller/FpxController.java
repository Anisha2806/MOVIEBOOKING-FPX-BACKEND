
package com.example.MovieBooking.payment.controller;

import com.example.MovieBooking.payment.dto.mobi.MobiFpxBankResponse;
import com.example.MovieBooking.payment.dto.request.InitiateFpxPaymentRequest;
import com.example.MovieBooking.payment.dto.response.InitiateFpxPaymentResponse;
import com.example.MovieBooking.payment.dto.mobi.MobiFpxStatusResponse;
import java.util.Map;
import com.example.MovieBooking.payment.service.FpxService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments/fpx")
@RequiredArgsConstructor
public class FpxController {

    private final FpxService fpxService;

    @GetMapping("/banks")
    public MobiFpxBankResponse getAvailableBanks() {

        return fpxService.getAvailableBanks();
    }

    @PostMapping("/initiate")
    public InitiateFpxPaymentResponse initiatePayment(

            @RequestHeader("X-User-Id") Long userId,

            @RequestBody InitiateFpxPaymentRequest request
    ) {

        return fpxService.initiatePayment(
                userId,
                request
        );
    }

    @GetMapping("/status")
    public MobiFpxStatusResponse getTransactionStatus(
            @RequestParam("search key") String orderId
    ) {
        return fpxService.checkTransactionStatus(orderId);
    }

    @GetMapping("/checksum")
    public Map<String, String> checksum(
            @RequestParam String amount,
            @RequestParam String sellerOrderNo
    ) {
        String normalizedAmount = new java.math.BigDecimal(amount)
                .setScale(2)
                .toPlainString();
        String checksum = fpxService.generateChecksum(normalizedAmount, sellerOrderNo);
        return Map.of(
                "plaintext", normalizedAmount + "|" + sellerOrderNo + "|" + fpxService.getSubMid(),
                "mid", fpxService.getMid(),
                "tid", fpxService.getTid(),
                "checksum", checksum
        );
    }

    @GetMapping("/redirect/{sellerOrderNo}")
    public ResponseEntity<String> redirectToMobi(
            @PathVariable String sellerOrderNo
    ) {

        String html =
                fpxService.createMobiPaymentForm(
                        sellerOrderNo
                );

        return ResponseEntity.ok()
                .header(
                        "Content-Type",
                        "text/html"
                )
                .body(html);
    }
}