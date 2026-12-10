//package com.example.MovieBooking.payment.service;
//
//import com.example.MovieBooking.payment.config.MobiProperties;
//import com.example.MovieBooking.payment.security.MobiChecksumUtil;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//public class MobiChecksumService {
//
//    private final MobiProperties mobiProperties;
//
//    public String generateChecksum(
//            String amount,
//            String sellerOrderNo
//    ) {
//
//     
//        // CHECKSUM INPUT
//     
//
//        String checksumInput =
//                amount
//                        + "|"
//                        + sellerOrderNo
//                        + "|"
//                        + mobiProperties.getSubMID();
//
//
//     
//        // ENCRYPT
//     
//
//        return MobiChecksumUtil.encryptPayload(
//                checksumInput,
//                mobiProperties.getParam1(),
//                mobiProperties.getParam2()
//        );
//    }
//}

package com.example.MovieBooking.payment.service;

import com.example.MovieBooking.payment.config.MobiProperties;
import com.example.MovieBooking.payment.security.MobiChecksumUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@Slf4j
@RequiredArgsConstructor
public class MobiChecksumService {

    private static final int ITERATION_COUNT = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int IV_LENGTH = 16;

    private final MobiProperties mobiProperties;

    public String generateChecksum(
            String amount,
            String sellerOrderNo,
            String subMID
    ) {

        String input =
                amount
                        + "|"
                        + sellerOrderNo
                        + "|"
                        + subMID;

        return MobiChecksumUtil.encryptPayload(
                input,
                mobiProperties.getParam1(),
                mobiProperties.getParam2()
        );
    }

    public String decryptChecksum(
            String encryptedChecksum
    ) {

     
        // DECRYPT
     

        return MobiChecksumUtil.decryptPayload(
                encryptedChecksum,
                mobiProperties.getParam1(),
                mobiProperties.getParam2()
        );
    }
    public boolean verifyChecksum(
            String encryptedChecksum,
            String amount,
            String sellerOrderNo,
            String subMID
    ) {
        try {
            String decrypted = decryptChecksum(encryptedChecksum);

            String expected =
                    amount + "|" + sellerOrderNo + "|" + subMID;

            log.info("========== MOBI CHECKSUM DEBUG ==========");
            log.info("Encrypted : {}", encryptedChecksum);
            log.info("Decrypted : [{}]", decrypted);
            log.info("Expected  : [{}]", expected);
            log.info("=========================================");

            return decrypted.equals(expected);

        } catch (Exception e) {
            log.error("Checksum decryption failed", e);
            return false;
        }
    }
    }

