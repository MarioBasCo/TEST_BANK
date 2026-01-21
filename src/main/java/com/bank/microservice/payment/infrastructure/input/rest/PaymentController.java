package com.bank.microservice.payment.infrastructure.input.rest;

import com.bank.microservice.payment.application.ports.in.InitiatePaymentUseCase;
import com.bank.microservice.payment.application.ports.in.RetrievePaymentUseCase;
import com.bank.microservice.payment.infrastructure.input.rest.api.PaymentInitiationApi;
import com.bank.microservice.payment.infrastructure.input.rest.dto.PaymentOrderCreationResponse;
import com.bank.microservice.payment.infrastructure.input.rest.dto.PaymentOrderDetails;
import com.bank.microservice.payment.infrastructure.input.rest.dto.PaymentOrderInitiation;
import com.bank.microservice.payment.infrastructure.input.rest.dto.PaymentStatusReport;
import com.bank.microservice.payment.infrastructure.input.rest.mapper.RestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PaymentController implements PaymentInitiationApi {

    private final InitiatePaymentUseCase initiateUseCase;
    private final RetrievePaymentUseCase retrieveUseCase;
    private final RestMapper mapper;

    @Override
    public ResponseEntity<PaymentOrderCreationResponse> initiatePaymentOrder(@Valid PaymentOrderInitiation request) {
        var domainOrder = mapper.toDomain(request);
        var createdOrder = initiateUseCase.initiate(domainOrder);
        return new ResponseEntity<>(mapper.toResponse(createdOrder), HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<PaymentOrderDetails> retrievePaymentOrder(String id) {
        var domainOrder = retrieveUseCase.getPaymentOrder(id);
        return ResponseEntity.ok(mapper.toDetailsResponse(domainOrder));
    }


    @Override
    public ResponseEntity<PaymentStatusReport> retrievePaymentOrderStatus(String id) {
        var domainOrder = retrieveUseCase.getPaymentOrder(id);
        return ResponseEntity.ok(mapper.toStatusResponse(domainOrder));
    }
}
