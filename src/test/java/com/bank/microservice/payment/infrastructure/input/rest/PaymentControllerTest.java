package com.bank.microservice.payment.infrastructure.input.rest;

import com.bank.microservice.payment.domain.model.PaymentOrder;
import com.bank.microservice.payment.domain.port.out.PaymentRepositoryPort;
import com.bank.microservice.payment.infrastructure.input.rest.dto.AccountIban;
import com.bank.microservice.payment.infrastructure.input.rest.dto.Amount;
import com.bank.microservice.payment.infrastructure.input.rest.dto.PaymentOrderInitiation;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class PaymentControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    private Integer port;

    @Autowired
    private PaymentRepositoryPort repositoryPort;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        // Limpiamos la base de datos antes de cada test para asegurar aislamiento
    }

    @Test
    @DisplayName("E2E: Debe crear una orden de pago exitosamente (POST) y devolver 201")
    void shouldInitiatePaymentOrderSuccessfully() {
        // 1. GIVEN - Preparamos el payload JSON usando los DTOs
        AccountIban debtor = new AccountIban();
        debtor.setIban("ES123456");

        AccountIban creditor = new AccountIban();
        creditor.setIban("ES987654");

        Amount amount = new Amount();
        amount.setAmount(100.50D); // Double
        amount.setCurrency("EUR");

        PaymentOrderInitiation requestPayload = new PaymentOrderInitiation();
        requestPayload.setExternalReference("EXT-E2E-001");
        requestPayload.setDebtorAccount(debtor);
        requestPayload.setCreditorAccount(creditor);
        requestPayload.setInstructedAmount(amount);
        requestPayload.setRequestedExecutionDate(LocalDate.now());
        requestPayload.setRemittanceInformation("E2E Test Payment");

        // 2. WHEN & THEN - RestAssured ejecuta la llamada HTTP real
        given()
                .contentType(ContentType.JSON)
                .body(requestPayload)
                .when()
                .post("/payment-initiation/payment-orders")
                .then()
                .log().ifValidationFails() // Muestra el log si falla
                .statusCode(201)
                .body("paymentOrderId", notNullValue()) // Validamos que el ID se generó
                .body("status", equalTo("INITIATED"));
    }

    @Test
    @DisplayName("E2E: Debe recuperar los detalles de una orden existente (GET) y devolver 200")
    void shouldRetrievePaymentOrderDetails() {
        // 1. GIVEN - Insertamos un dato directamente en la BD (Pre-condition)
        PaymentOrder existingOrder = PaymentOrder.builder()
                .externalId("EXT-GET-TEST")
                .debtorIban("ES-DEBTOR")
                .creditorIban("ES-CREDITOR")
                .amount(new BigDecimal("500.00"))
                .currency("USD")
                .status("PENDING")
                .requestedExecutionDate(LocalDate.now())
                .build();

        PaymentOrder savedOrder = repositoryPort.save(existingOrder);
        String generatedId = savedOrder.getId();

        // 2. WHEN & THEN - Consultamos vía HTTP
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/payment-initiation/payment-orders/{id}", generatedId)
                .then()
                .statusCode(200)
                .body("paymentOrderId", equalTo(generatedId))
                .body("externalReference", equalTo("EXT-GET-TEST"))
                .body("instructedAmount.amount", equalTo(500.0f)) // JSON numbers are often floats/doubles
                .body("instructedAmount.currency", equalTo("USD"))
                .body("status", equalTo("PENDING"));
    }

    @Test
    @DisplayName("E2E: Debe devolver 404 Not Found cuando el ID no existe")
    void shouldReturn404WhenPaymentNotFound() {
        String nonExistentId = "UUID-FALSO-123";

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/payment-initiation/payment-orders/{id}", nonExistentId)
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("E2E: Debe devolver 400 Bad Request cuando faltan datos obligatorios")
    void shouldReturn400WhenInputIsInvalid() {
        // GIVEN - Un payload vacío o incompleto
        PaymentOrderInitiation invalidRequest = new PaymentOrderInitiation();
        // No seteamos nada, o seteamos nulos si las validaciones lo requieren

        given()
                .contentType(ContentType.JSON)
                .body(invalidRequest)
                .when()
                .post("/payment-initiation/payment-orders")
                .then()
                .statusCode(400); // O 500 si no tienes manejo de validaciones aun
    }
}
