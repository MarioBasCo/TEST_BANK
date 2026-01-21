package com.bank.microservice.payment.infrastructure.input.rest.exception;

public class PaymentNotFoundException extends RuntimeException {
    public PaymentNotFoundException(String id) {
        super("Payment Order not found with ID: " + id);
    }
}
