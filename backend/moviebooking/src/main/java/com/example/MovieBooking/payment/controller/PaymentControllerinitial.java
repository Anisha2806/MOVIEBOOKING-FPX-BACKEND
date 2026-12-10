//package com.example.MovieBooking.payment.controller;
//
////returns form response
//import com.example.MovieBooking.payment.service.PaymentServiceinitial;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequiredArgsConstructor
//public class PaymentControllerinitial {
//
//
//
//    private final PaymentServiceinitial paymentServiceinitial;
//            @PostMapping(
//                value = "/payments/initiate/form/{bookingId}",
//                produces = MediaType.TEXT_HTML_VALUE
//        )
//        public ResponseEntity<String> initiatePayment(
//                @PathVariable Long bookingId
//        ) {
//
//            String html =
//                    paymentServiceinitial.initializePayment(bookingId);
//
//            return ResponseEntity
//                    .ok()
//                    .contentType(MediaType.TEXT_HTML)
//                    .body(html);
//        }
//
//
//@GetMapping(
//        value = "/payments/initiate/form/{bookingId}",
//        produces = MediaType.TEXT_HTML_VALUE
//)
//public ResponseEntity<String> initiatePaymentGet(
//        @PathVariable Long bookingId
//) {
//
//    String html =
//            paymentServiceinitial.initializePayment(bookingId);
//
//    return ResponseEntity
//            .ok()
//            .contentType(MediaType.TEXT_HTML)
//            .body(html);
//
//}
//}
