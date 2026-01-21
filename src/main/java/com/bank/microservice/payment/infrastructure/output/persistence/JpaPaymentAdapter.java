package com.bank.microservice.payment.infrastructure.output.persistence;

import com.bank.microservice.payment.domain.model.PaymentOrder;
import com.bank.microservice.payment.domain.port.out.PaymentRepositoryPort;
import com.bank.microservice.payment.infrastructure.output.persistence.entity.PaymentEntity;
import com.bank.microservice.payment.infrastructure.output.persistence.mapper.PersistenceMapper;
import com.bank.microservice.payment.infrastructure.output.persistence.repository.JpaPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPaymentAdapter implements PaymentRepositoryPort {

    private final JpaPaymentRepository jpaRepository;
    private final PersistenceMapper mapper;

    @Override
    public PaymentOrder save(PaymentOrder paymentOrder) {
        // 1. Convertir Dominio a Entidad
        PaymentEntity entity = mapper.toEntity(paymentOrder);

        // 2. Guardar en BD real
        PaymentEntity savedEntity = jpaRepository.save(entity);

        // 3. Devolver Dominio actualizado (con ID generado)
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<PaymentOrder> findById(String id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }
}