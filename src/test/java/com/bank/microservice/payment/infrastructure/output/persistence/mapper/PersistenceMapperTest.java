package com.bank.microservice.payment.infrastructure.output.persistence.mapper;

import com.bank.microservice.payment.domain.model.PaymentOrder;
import com.bank.microservice.payment.infrastructure.output.persistence.entity.PaymentEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PersistenceMapperTest {

    private PersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(PersistenceMapper.class);
    }

    @Test
    @DisplayName("Debe convertir Dominio a Entidad correctamente")
    void shouldMapDomainToEntity() {
        // GIVEN
        PaymentOrder domain = PaymentOrder.builder()
                .externalId("EXT-001")
                .debtorIban("ES123")
                .creditorIban("ES456")
                .amount(new BigDecimal("100.00"))
                .currency("EUR")
                .status("PENDING")
                .requestedExecutionDate(LocalDate.now())
                .build();

        // WHEN
        PaymentEntity entity = mapper.toEntity(domain);

        // THEN
        assertThat(entity).isNotNull();
        assertThat(entity.getExternalId()).isEqualTo(domain.getExternalId());
        assertThat(entity.getAmount()).isEqualTo(domain.getAmount());
        assertThat(entity.getStatus()).isEqualTo(domain.getStatus());
        // El ID debe ser nulo al crear la entidad antes de guardar
        assertThat(entity.getId()).isNull();
    }

    @Test
    @DisplayName("Debe convertir Entidad a Dominio correctamente")
    void shouldMapEntityToDomain() {
        // GIVEN
        PaymentEntity entity = new PaymentEntity();
        entity.setId("UUID-123");
        entity.setExternalId("EXT-001");
        entity.setAmount(new BigDecimal("50.50"));
        entity.setCurrency("USD");
        entity.setDebtorIban("ES111");
        entity.setCreditorIban("ES222");

        // WHEN
        PaymentOrder domain = mapper.toDomain(entity);

        // THEN
        assertThat(domain).isNotNull();
        assertThat(domain.getId()).isEqualTo(entity.getId());
        assertThat(domain.getExternalId()).isEqualTo(entity.getExternalId());
        assertThat(domain.getAmount()).isEqualTo(entity.getAmount());
    }
}
