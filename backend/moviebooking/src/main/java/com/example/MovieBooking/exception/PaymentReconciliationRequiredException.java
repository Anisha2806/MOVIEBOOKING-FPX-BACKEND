package com.example.MovieBooking.exception;



public class PaymentReconciliationRequiredException
        extends RuntimeException {

    public PaymentReconciliationRequiredException(String message) {
        super(message);
    }
}
