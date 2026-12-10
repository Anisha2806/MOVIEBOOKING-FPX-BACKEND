package com.example.MovieBooking.fpx_payment.service;

// returns response from payments.asp

import com.example.MovieBooking.booking.entity.Booking;
import com.example.MovieBooking.booking.enums.BookingStatus;
import com.example.MovieBooking.booking.repository.BookingRepository;
import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.payment.config.MobiProperties;
import com.example.MovieBooking.payment.security.MobiChecksumUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final BookingRepository bookingRepository;

    private final MobiProperties mobiProperties;

    private final RestClient restClient = RestClient.create();


    // INITIALIZE PAYMENT


    @Transactional
    public String initializePayment(Long bookingId) {


        // FIND BOOKING


        Booking booking =
                bookingRepository.findById(bookingId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Booking not found with id: "
                                                + bookingId
                                )
                        );


        // VALIDATE BOOKING STATUS


        if (booking.getStatus()
                != BookingStatus.PENDING) {

            throw new ResourceConflictException(
                    "Payment is not allowed for booking: "
                            + booking.getBookingReference()
            );
        }


        // GET BOOKING PAYMENT VALUES


        String amount =
                booking.getTotalAmount()
                        .setScale(2)
                        .toPlainString();

        String sellerOrderNo =
                booking.getSellerOrderNo();


        // GET BUYER DETAILS


        String buyerName = booking.getUser().getFirstName() + " " + booking.getUser().getLastName();

        String email =
                booking.getUser().getEmail();


        // MOBI CONFIGURATION


        String redirectUrl =
                mobiProperties.getRedirectUrl();

        String bankType =
                mobiProperties.getBankType();

        String mid =
                mobiProperties.getMid();

        String tid =
                mobiProperties.getTid();

        String merchantName =
                mobiProperties.getMerchantName();

        String bank =
                mobiProperties.getBank();

        String service =
                mobiProperties.getService();

        String subMID =
                mobiProperties.getSubMid();


        // GENERATE CHECKSUM


        /*
         * Checksum input:
         *
         * amount|sellerOrderNo|subMID
         */

        String input =
                amount
                        + "|"
                        + sellerOrderNo
                        + "|"
                        + subMID;


        String checkSum =
                MobiChecksumUtil.encryptPayload(
                        input,
                        mobiProperties.getParam1(),
                        mobiProperties.getParam2()
                );


        // BUILD FORM DATA


        String formData =
                "amount=" + amount
                        + "&redirectUrl=" + redirectUrl
                        + "&sellerOrderNo=" + sellerOrderNo
                        + "&bankType=" + bankType
                        + "&mid=" + mid
                        + "&buyerName=" + buyerName
                        + "&tid=" + tid
                        + "&merchantName=" + merchantName
                        + "&bank=" + bank
                        + "&service=" + service
                        + "&email=" + email
                        + "&subMID=" + subMID
                        + "&checkSum=" + checkSum;


        // CALL GOMOBI


        return restClient
                .post()
                .uri(
                        "https://m-uat.gomobi.io/payment/DirectToFPX.aspx"
                )
                .contentType(
                        MediaType.APPLICATION_FORM_URLENCODED
                )
                .body(formData)
                .retrieve()
                .body(String.class);
    }


}