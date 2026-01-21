package com.bank.microservice.payment.infrastructure.output.persistence.repository;

import com.bank.microservice.payment.infrastructure.output.persistence.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaPaymentRepository extends JpaRepository<PaymentEntity, String> {

}
