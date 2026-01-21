package com.bank.microservice.payment.infrastructure.output.persistence;

import com.bank.microservice.payment.domain.model.PaymentOrder;
import com.bank.microservice.payment.infrastructure.output.persistence.entity.PaymentEntity;
import com.bank.microservice.payment.infrastructure.output.persistence.mapper.PersistenceMapperImpl;
import com.bank.microservice.payment.infrastructure.output.persistence.repository.JpaPaymentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) // Desactiva H2 para usar el contenedor
// Importamos explícitamente el Adapter y la implementación generada del Mapper
@Import({JpaPaymentAdapter.class, PersistenceMapperImpl.class})
class JpaPaymentAdapterTest {

    // Definimos el contenedor de PostgreSQL
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private JpaPaymentAdapter adapter; // Clase bajo prueba

    @Autowired
    private JpaPaymentRepository jpaRepository; // Para verificar efectos colaterales en BD

    @Test
    @DisplayName("Guardar: Debe persistir el PaymentOrder y generar un ID")
    void shouldSavePaymentOrder() {
        // 1. GIVEN
        PaymentOrder newOrder = PaymentOrder.builder()
                .externalId("EXT-INTEGRATION-001")
                .debtorIban("ES-DEBTOR-1")
                .creditorIban("ES-CREDITOR-1")
                .amount(new BigDecimal("1500.00"))
                .currency("EUR")
                .status("INITIATED")
                .requestedExecutionDate(LocalDate.now())
                .build();

        // 2. WHEN
        PaymentOrder savedOrder = adapter.save(newOrder);

        // 3. THEN (Verificaciones del retorno)
        assertThat(savedOrder).isNotNull();
        assertThat(savedOrder.getId()).isNotNull(); // El ID debe haber sido generado
        assertThat(savedOrder.getExternalId()).isEqualTo(newOrder.getExternalId());

        // 4. THEN (Verificación directa en Base de Datos)
        Optional<PaymentEntity> entityInDb = jpaRepository.findById(savedOrder.getId());
        assertThat(entityInDb).isPresent();
        assertThat(entityInDb.get().getAmount()).isEqualByComparingTo(new BigDecimal("1500.00"));
    }

    @Test
    @DisplayName("BuscarPorId: Debe recuperar un PaymentOrder existente")
    void shouldFindPaymentOrderById() {
        // 1. GIVEN (Preparamos datos directamente en el repositorio)
        PaymentEntity entity = new PaymentEntity();
        entity.setExternalId("EXT-FIND-002");
        entity.setDebtorIban("ES-D");
        entity.setCreditorIban("ES-C");
        entity.setAmount(new BigDecimal("99.99"));
        entity.setCurrency("USD");
        entity.setStatus("PENDING");

        PaymentEntity savedEntity = jpaRepository.save(entity);
        String generatedId = savedEntity.getId();

        // 2. WHEN (Usamos el adaptador)
        Optional<PaymentOrder> result = adapter.findById(generatedId);

        // 3. THEN
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(generatedId);
        assertThat(result.get().getExternalId()).isEqualTo("EXT-FIND-002");
        assertThat(result.get().getAmount()).isEqualByComparingTo(new BigDecimal("99.99"));
    }
}
