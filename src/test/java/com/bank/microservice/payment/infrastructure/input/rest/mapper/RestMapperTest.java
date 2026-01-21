package com.bank.microservice.payment.infrastructure.input.rest.mapper;

import com.bank.microservice.payment.domain.model.PaymentOrder;
import com.bank.microservice.payment.infrastructure.input.rest.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RestMapperTest {

    private RestMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(RestMapper.class);
    }

    @Test
    @DisplayName("Debe mapear PaymentOrderInitiation (DTO) a PaymentOrder (Dominio) convirtiendo Double a BigDecimal")
    void shouldMapDtoToDomain() {
        // 1. GIVEN
        AccountIban debtor = new AccountIban();
        debtor.setIban("ES1234567890");

        AccountIban creditor = new AccountIban();
        creditor.setIban("ES0987654321");

        Amount amount = new Amount();
        amount.setAmount(100.50D);
        amount.setCurrency("EUR");

        PaymentOrderInitiation dto = new PaymentOrderInitiation();
        dto.setExternalReference("EXT-TEST-001");
        dto.setDebtorAccount(debtor);
        dto.setCreditorAccount(creditor);
        dto.setInstructedAmount(amount);
        dto.setRemittanceInformation("Pago de prueba");
        dto.setRequestedExecutionDate(LocalDate.now());

        // 2. WHEN
        PaymentOrder result = mapper.toDomain(dto);

        // 3. THEN
        assertThat(result).isNotNull();
        assertThat(result.getExternalId()).isEqualTo(dto.getExternalReference());

        assertThat(result.getDebtorIban()).isEqualTo(debtor.getIban());
        assertThat(result.getCreditorIban()).isEqualTo(creditor.getIban());

        assertThat(result.getAmount()).isNotNull();
        assertThat(result.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(100.50));

        assertThat(result.getCurrency()).isEqualTo(amount.getCurrency());
    }

    @Test
    @DisplayName("Debe mapear PaymentOrder (Dominio) a PaymentOrderCreationResponse (DTO)")
    void shouldMapDomainToCreationResponse() {
        // 1. GIVEN
        PaymentOrder domain = PaymentOrder.builder()
                .id("PO-GUID-123")
                .status("INITIATED")
                .build();

        // 2. WHEN
        PaymentOrderCreationResponse response = mapper.toResponse(domain);

        // 3. THEN
        assertThat(response).isNotNull();
        assertThat(response.getPaymentOrderId()).isEqualTo(domain.getId());
        assertThat(response.getStatus()).isEqualTo(domain.getStatus());
    }

    @Test
    @DisplayName("Debe mapear PaymentOrder (Dominio) a PaymentOrderDetails (DTO) convirtiendo BigDecimal a Double")
    void shouldMapDomainToDetailsResponse() {
        // 1. GIVEN
        PaymentOrder domain = PaymentOrder.builder()
                .id("PO-GUID-123")
                .externalId("EXT-001")
                .debtorIban("ES-DEBTOR")
                .creditorIban("ES-CREDITOR")
                .amount(new BigDecimal("500.00"))
                .currency("USD")
                .status("INITIATED")
                .build();

        // 2. WHEN
        PaymentOrderDetails details = mapper.toDetailsResponse(domain);

        // 3. THEN
        assertThat(details).isNotNull();
        assertThat(details.getPaymentOrderId()).isEqualTo(domain.getId());

        assertThat(details.getInstructedAmount()).isNotNull();

        assertThat(details.getInstructedAmount().getAmount()).isEqualTo(500.00D);
        assertThat(details.getInstructedAmount().getCurrency()).isEqualTo(domain.getCurrency());
    }
}