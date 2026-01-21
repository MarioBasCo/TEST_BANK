package com.bank.microservice.payment.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // Configuración de la Información General
                .info(new Info()
                        .title("Payment Initiation API")
                        .version("1.0.0")
                        .description("Microservicio para la orquestación y gestión de órdenes de pago alineado al estándar BIAN.")
                        .contact(new Contact()
                                .name("Equipo de Arquitectura")
                                .email("arquitectura@banco.com")
                                .url("https://banco.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://springdoc.org")))
                // Configuración de Servidores (Para probar en Local/Dev/QA desde la misma UI)
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Servidor Local"),
                        new Server().url("https://dev.banco.com/api").description("Ambiente de Desarrollo")
                ));
    }
}
