package com.example.MovieBooking.user.service.otp;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OtpEmailServiceImpl implements OtpEmailService {

    private final JavaMailSender mailSender;
    @Value("${app.mail.from}")
    private String fromEmail;
    @Override
    public void sendOtp(
            String email,
            String otp
    ) {

        MimeMessage message =
                mailSender.createMimeMessage();

        try {

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            message,
                            true,
                            "UTF-8"
                    );

            helper.setFrom(fromEmail);
            helper.setTo(email);

            helper.setSubject(
                    "Password Reset OTP"
            );

            String htmlContent = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport"
                              content="width=device-width, initial-scale=1.0">
                    </head>

                    <body style="
                        margin: 0;
                        padding: 0;
                        background-color: #f4f4f4;
                        font-family: Arial, Helvetica, sans-serif;
                    ">

                        <div style="
                            max-width: 600px;
                            margin: 40px auto;
                            background-color: #ffffff;
                            border-radius: 12px;
                            overflow: hidden;
                            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
                        ">

                            <!-- Header -->
                            <div style="
                                background-color: #e50914;
                                padding: 25px;
                                text-align: center;
                                color: white;
                            ">

                                <h1 style="
                                    margin: 0;
                                    font-size: 28px;
                                ">
                                    Book My Show
                                </h1>

                                <p style="
                                    margin: 8px 0 0;
                                    font-size: 14px;
                                ">
                                    Password Reset
                                </p>

                            </div>


                            <!-- Content -->
                            <div style="
                                padding: 35px;
                                text-align: center;
                            ">

                                <h2 style="
                                    color: #333333;
                                    margin-top: 0;
                                ">
                                    Reset Your Password
                                </h2>

                                <p style="
                                    color: #666666;
                                    font-size: 15px;
                                    line-height: 1.6;
                                ">
                                    We received a request to reset your
                                    Book My Show account password.
                                </p>

                                <p style="
                                    color: #666666;
                                    font-size: 15px;
                                ">
                                    Use the OTP below to continue:
                                </p>


                                <!-- OTP -->
                                <div style="
                                    margin: 30px 0;
                                    padding: 18px;
                                    background-color: #f8f8f8;
                                    border: 2px dashed #e50914;
                                    border-radius: 8px;
                                ">

                                    <span style="
                                        font-size: 32px;
                                        font-weight: bold;
                                        letter-spacing: 8px;
                                        color: #e50914;
                                    ">
                                        %s
                                    </span>

                                </div>


                                <p style="
                                    color: #555555;
                                    font-size: 14px;
                                ">
                                    This OTP is valid for
                                    <strong>10 minutes</strong>.
                                </p>

                                <p style="
                                    color: #777777;
                                    font-size: 13px;
                                    line-height: 1.5;
                                    margin-top: 25px;
                                ">
                                    If you did not request a password reset,
                                    please ignore this email.
                                </p>

                            </div>


                            <!-- Footer -->
                            <div style="
                                background-color: #f7f7f7;
                                padding: 20px;
                                text-align: center;
                                color: #999999;
                                font-size: 12px;
                            ">

                                <p style="margin: 0;">
                                    © 2026 Book My Show. All rights reserved.
                                </p>

                                <p style="
                                    margin: 8px 0 0;
                                ">
                                    This is an automated email.
                                    Please do not reply.
                                </p>

                            </div>

                        </div>

                    </body>
                    </html>
                    """.formatted(otp);

            helper.setText(
                    htmlContent,
                    true
            );

            mailSender.send(message);

        } catch (MessagingException exception) {
            exception.printStackTrace();
            throw new RuntimeException(
                    "Failed to send password reset OTP email",
                    exception
            );
        }
    }
}