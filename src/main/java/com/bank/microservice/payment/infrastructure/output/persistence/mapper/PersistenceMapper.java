package com.bank.microservice.payment.infrastructure.output.persistence.mapper;

import com.bank.microservice.payment.domain.model.PaymentOrder;
import com.bank.microservice.payment.infrastructure.output.persistence.entity.PaymentEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PersistenceMapper {

    // Dominio -> Entidad (Para guardar)
    PaymentEntity toEntity(PaymentOrder domain);

    // Entidad -> Dominio (Para leer)
    PaymentOrder toDomain(PaymentEntity entity);
}