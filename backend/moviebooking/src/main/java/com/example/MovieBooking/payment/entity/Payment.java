package com.example.MovieBooking.payment.entity;

import com.example.MovieBooking.booking.entity.Booking;
import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.payment.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(
        name = "payments",
        indexes = {
                @Index(name = "idx_payment_booking_id", columnList = "booking_id"),
                @Index(name = "idx_payment_order_no", columnList = "seller_order_no")
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_payment_fpx_txn_id",
                        columnNames = "fpx_txn_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Our internal booking.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "booking_id",
            nullable = false,
            unique = true
    )
    private Booking booking;

    /**
     * Amount sent to Mobi.
     */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    /**
     * Our unique transaction/order number.
     * Sent to Mobi as sellerOrderNo.
     */
    @Column(name = "seller_order_no", nullable = false, unique = true)
    private String sellerOrderNo;

    /**
     * Current payment status in our system.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    /**
     * Bank selected by the customer.
     * Example: TEST0021
     */
    @Column(name = "bank_code")
    private String bankCode;

    /**
     * FPX transaction ID received from Mobi.
     */
    @Column(name = "fpx_txn_id")
    private String fpxTxnId;

    /**
     * FPX RRN.
     */
    private String rrn;

    /**
     * Mobi transaction ID.
     */
    private String txnId;

    /*
     * Debit authorization code.
     * 00 = Approved.
     */
    private String debitAuthCode;

    /**
     * Credit authorization code.
     */
    private String creditAuthCode;

    /**
     * Mobi internal reference.
     */
    private String mobiLink;

    /**
     * Merchant transaction ID.
     */
    private String tid;

    @Column(precision = 10, scale = 2)
    private BigDecimal refundAmount;

}