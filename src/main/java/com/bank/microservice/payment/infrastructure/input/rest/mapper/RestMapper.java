package com.bank.microservice.payment.infrastructure.input.rest.mapper;

import com.bank.microservice.payment.domain.model.PaymentOrder;
import com.bank.microservice.payment.infrastructure.input.rest.dto.PaymentOrderDetails;
import com.bank.microservice.payment.infrastructure.input.rest.dto.PaymentOrderInitiation;
import com.bank.microservice.payment.infrastructure.input.rest.dto.PaymentOrderCreationResponse;
import com.bank.microservice.payment.infrastructure.input.rest.dto.PaymentStatusReport;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RestMapper {

    @Mapping(source = "externalReference", target = "externalId")
    @Mapping(source = "debtorAccount.iban", target = "debtorIban")
    @Mapping(source = "creditorAccount.iban", target = "creditorIban")
    @Mapping(source = "instructedAmount.amount", target = "amount")
    @Mapping(source = "instructedAmount.currency", target = "currency")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    PaymentOrder toDomain(PaymentOrderInitiation dto);

    @Mapping(source = "id", target = "paymentOrderId")
    @Mapping(source = "status", target = "status")
    PaymentOrderCreationResponse toResponse(PaymentOrder domain);

    @Mapping(source = "id", target = "paymentOrderId")
    @Mapping(source = "externalId", target = "externalReference")
    @Mapping(source = "debtorIban", target = "debtorAccount.iban")
    @Mapping(source = "creditorIban", target = "creditorAccount.iban")
    @Mapping(source = "amount", target = "instructedAmount.amount")
    @Mapping(source = "currency", target = "instructedAmount.currency")
    PaymentOrderDetails toDetailsResponse(PaymentOrder domain);

    @Mapping(source = "id", target = "paymentOrderId")
    @Mapping(source = "status", target = "status")
    PaymentStatusReport toStatusResponse(PaymentOrder domain);
}
