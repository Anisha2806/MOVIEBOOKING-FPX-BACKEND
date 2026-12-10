package com.example.MovieBooking.payment.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.spec.PBEKeySpec;

public final class MobiChecksumUtil {

    private static final int ITERATION_COUNT = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int IV_LENGTH = 16;

    private MobiChecksumUtil() {
    }

    public static String encryptPayload(
            String input,
            String param1,
            String param2
    ) {

        try {

         
            // GENERATE RANDOM IV
         

            SecureRandom secureRandom =
                    new SecureRandom();

            byte[] iv =
                    new byte[IV_LENGTH];

            secureRandom.nextBytes(iv);

            IvParameterSpec ivSpec =
                    new IvParameterSpec(iv);


         
            // DERIVE AES KEY
         

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            KeySpec spec =
                    new PBEKeySpec(
                            param1.toCharArray(),
                            param2.getBytes(StandardCharsets.UTF_8),
                            ITERATION_COUNT,
                            KEY_LENGTH
                    );

            SecretKeySpec secretKeySpec =
                    new SecretKeySpec(
                            factory
                                    .generateSecret(spec)
                                    .getEncoded(),
                            "AES"
                    );


         
            // AES-CBC ENCRYPTION
         

            Cipher cipher =
                    Cipher.getInstance(
                            "AES/CBC/PKCS5Padding"
                    );

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKeySpec,
                    ivSpec
            );


            byte[] cipherText =
                    cipher.doFinal(
                            input.getBytes(StandardCharsets.UTF_8)
                    );


         
            // COMBINE IV + CIPHERTEXT
         

            byte[] encryptedData =
                    new byte[
                            iv.length + cipherText.length
                            ];

            System.arraycopy(
                    iv,
                    0,
                    encryptedData,
                    0,
                    iv.length
            );

            System.arraycopy(
                    cipherText,
                    0,
                    encryptedData,
                    iv.length,
                    cipherText.length
            );


         
            // BASE64
         

            return Base64.getEncoder()
                    .encodeToString(encryptedData);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Failed to encrypt Mobi checksum",
                    e
            );
        }
    }

    public static String decryptPayload(
            String signature,
            String mobiKey,
            String salt
    ) {
        try {

         
            // DECODE BASE64
         

            byte[] encryptedData =
                    Base64.getDecoder()
                            .decode(signature);


         
            // VALIDATE PAYLOAD
         

            if (encryptedData.length <= IV_LENGTH) {
                throw new IllegalArgumentException(
                        "Invalid encrypted payload"
                );
            }


         
            // EXTRACT IV
         

            byte[] iv =
                    new byte[IV_LENGTH];

            System.arraycopy(
                    encryptedData,
                    0,
                    iv,
                    0,
                    IV_LENGTH
            );

            IvParameterSpec ivSpec =
                    new IvParameterSpec(iv);


         
            // DERIVE AES KEY
         

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            KeySpec spec =
                    new PBEKeySpec(
                            mobiKey.toCharArray(),
                            salt.getBytes(StandardCharsets.UTF_8),
                            ITERATION_COUNT,
                            KEY_LENGTH
                    );

            SecretKey tmp =
                    factory.generateSecret(spec);

            SecretKeySpec secretKeySpec =
                    new SecretKeySpec(
                            tmp.getEncoded(),
                            "AES"
                    );


         
            // AES-CBC DECRYPTION
         

            Cipher cipher =
                    Cipher.getInstance(
                            "AES/CBC/PKCS5Padding"
                    );

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKeySpec,
                    ivSpec
            );


         
            // EXTRACT CIPHERTEXT
         

            byte[] cipherText =
                    new byte[
                            encryptedData.length - IV_LENGTH
                            ];

            System.arraycopy(
                    encryptedData,
                    IV_LENGTH,
                    cipherText,
                    0,
                    cipherText.length
            );


         
            // DECRYPT
         

            byte[] decryptedText =
                    cipher.doFinal(cipherText);


         
            // RETURN ORIGINAL PAYLOAD
         

            return new String(
                    decryptedText,
                    StandardCharsets.UTF_8
            );

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Failed to decrypt Mobi checksum",
                    e
            );
        }
    }
}