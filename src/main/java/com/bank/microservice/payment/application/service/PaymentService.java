package com.bank.microservice.payment.application.service;

import com.bank.microservice.payment.application.ports.in.InitiatePaymentUseCase;
import com.bank.microservice.payment.application.ports.in.RetrievePaymentUseCase;
import com.bank.microservice.payment.infrastructure.input.rest.exception.PaymentNotFoundException;
import com.bank.microservice.payment.domain.model.PaymentOrder;
import com.bank.microservice.payment.domain.port.out.PaymentRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService implements InitiatePaymentUseCase, RetrievePaymentUseCase {

    private final PaymentRepositoryPort paymentRepositoryPort;

    @Override
    @Transactional
    public PaymentOrder initiate(PaymentOrder paymentOrder) {
        log.info("Iniciando orden de pago con referencia externa: {}", paymentOrder.getExternalId());

        if (paymentOrder.getStatus() == null) {
            paymentOrder.setStatus("INITIATED");
        }

        PaymentOrder savedOrder = paymentRepositoryPort.save(paymentOrder);

        log.info("Orden creada exitosamente con ID interno: {}", savedOrder.getId());
        return savedOrder;
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentOrder getPaymentOrder(String id) {
        log.info("Buscando orden de pago ID: {}", id);

        return paymentRepositoryPort.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
    }
}
