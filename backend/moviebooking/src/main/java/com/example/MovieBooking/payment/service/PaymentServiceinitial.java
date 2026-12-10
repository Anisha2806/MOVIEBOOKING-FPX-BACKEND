//package com.example.MovieBooking.payment.service;
//
////returns form response
//import com.example.MovieBooking.booking.entity.Booking;
//import com.example.MovieBooking.booking.enums.BookingStatus;
//import com.example.MovieBooking.booking.repository.BookingRepository;
//import com.example.MovieBooking.exception.ResourceConflictException;
//import com.example.MovieBooking.exception.ResourceNotFoundException;
//import com.example.MovieBooking.payment.config.MobiProperties;
//import com.example.MovieBooking.payment.security.MobiChecksumUtil;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//public class PaymentServiceinitial {
//
//private final BookingRepository bookingRepository;
//private final MobiProperties mobiProperties;
//
//    // INITIALIZE PAYMENT
//
//
//        public String initializePayment(Long bookingId) {
//
//
//            // FIND BOOKING
//
//
//            Booking booking =
//                    bookingRepository.findById(bookingId)
//                            .orElseThrow(() ->
//                                    new ResourceNotFoundException(
//                                            "Booking not found with id: "
//                                                    + bookingId
//                                    )
//                            );
//
//
//
//            // VALIDATE BOOKING STATUS
//
//
//            if (booking.getStatus() != BookingStatus.PENDING) {
//
//                throw new ResourceConflictException(
//                        "Payment is not allowed for booking: "
//                                + booking.getBookingReference()
//                );
//            }
//
//
//
//            // PAYMENT VALUES
//
//
//            String amount =
//                    booking.getTotalAmount()
//                            .setScale(2)
//                            .toPlainString();
//
//            String sellerOrderNo =
//                    booking.getSellerOrderNo();
//
//
//
//            // BUYER DETAILS
//
//
//            String buyerName =
//                    booking.getUser().getFirstName()
//                            + " "
//                            + booking.getUser().getLastName();
//
//            String email =
//                    booking.getUser().getEmail();
//
//
//
//            // MOBI CONFIGURATION
//
//
//            String redirectUrl =
//                    mobiProperties.getRedirectUrl();
//
//            String bankType =
//                    mobiProperties.getBankType();
//
//            String mid =
//                    mobiProperties.getMid();
//
//            String tid =
//                    mobiProperties.getTid();
//
//            String merchantName =
//                    mobiProperties.getMerchantName();
//
//            String bank =
//                    mobiProperties.getBank();
//
//            String service =
//                    mobiProperties.getService();
//
//            String subMID =
//                    mobiProperties.getSubMid();
//
//
//
//            // GENERATE CHECKSUM
//
//
//            /*
//             * Checksum input:
//             *
//             * amount|sellerOrderNo|subMID
//             */
//
//            String input =
//                    amount
//                            + "|"
//                            + sellerOrderNo
//                            + "|"
//                            + subMID;
//
//
//            String checkSum =
//                    MobiChecksumUtil.encryptPayload(
//                            input,
//                            mobiProperties.getParam1(),
//                            mobiProperties.getParam2()
//                    );
//
//
//
//            // CREATE HTML FORM
//
//
//            return """
//                <!DOCTYPE html>
//                <html>
//                <head>
//                    <meta charset="UTF-8">
//                    <title>Redirecting to FPX</title>
//                </head>
//
//                <body>
//
//                    <p>Redirecting to Mobi FPX...</p>
//
//                    <form id="mobiForm"
//                          method="POST"
//                          action="https://m-uat.gomobi.io/payment/DirectToFPX.aspx">
//
//                        <input type="hidden"
//                               name="amount"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="redirectUrl"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="sellerOrderNo"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="bankType"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="mid"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="buyerName"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="tid"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="merchantName"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="bank"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="service"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="email"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="subMID"
//                               value="%s">
//
//                        <input type="hidden"
//                               name="checkSum"
//                               value="%s">
//
//                    </form>
//
//
//                    <script>
//                        document.getElementById("mobiForm").submit();
//                    </script>
//
//                </body>
//                </html>
//                """.formatted(
//                    escapeHtml(amount),
//                    escapeHtml(redirectUrl),
//                    escapeHtml(sellerOrderNo),
//                    escapeHtml(bankType),
//                    escapeHtml(mid),
//                    escapeHtml(buyerName),
//                    escapeHtml(tid),
//                    escapeHtml(merchantName),
//                    escapeHtml(bank),
//                    escapeHtml(service),
//                    escapeHtml(email),
//                    escapeHtml(subMID),
//                    escapeHtml(checkSum)
//            );
//
//
//        }
//
//
//
//        // HTML ESCAPE
//
//
//        private String escapeHtml(String value) {
//
//            if (value == null) {
//                return "";
//            }
//
//            return value
//                    .replace("&", "&amp;")
//                    .replace("\"", "&quot;")
//                    .replace("<", "&lt;")
//                    .replace(">", "&gt;")
//                    .replace("'", "&#39;");
//        }
//}
