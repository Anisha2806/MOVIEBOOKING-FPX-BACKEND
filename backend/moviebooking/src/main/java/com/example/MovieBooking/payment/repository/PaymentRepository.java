package com.example.MovieBooking.payment.repository;

import com.example.MovieBooking.payment.entity.Payment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Payment> findBySellerOrderNo(String sellerOrderNo);

    Optional<Payment> findByFpxTxnId(String fpxTxnId);

    Optional<Payment> findByBookingId(Long bookingId);

    boolean existsBySellerOrderNo(String sellerOrderNo);
}
