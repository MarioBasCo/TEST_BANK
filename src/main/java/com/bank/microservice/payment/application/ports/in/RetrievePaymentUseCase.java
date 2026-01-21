package com.bank.microservice.payment.application.ports.in;

import com.bank.microservice.payment.domain.model.PaymentOrder;

public interface RetrievePaymentUseCase {
    PaymentOrder getPaymentOrder(String id);
}