package com.bank.microservice.payment.domain.port.out;

import com.bank.microservice.payment.domain.model.PaymentOrder;
import java.util.Optional;

public interface PaymentRepositoryPort {
    PaymentOrder save(PaymentOrder paymentOrder);
    Optional<PaymentOrder> findById(String id);
}
