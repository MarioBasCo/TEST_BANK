# Servicio de Iniciación de Pagos

## Descripción general

Este proyecto es un microservicio REST para la iniciación de pagos, construido con Spring Boot. El servicio sigue los estándares BIAN (Banking Industry Architecture Network) y expone una API RESTful para iniciar y gestionar pagos.

## Contexto y decisiones de diseño

### Migración de SOAP a REST

Este servicio se originó a partir de un servicio SOAP heredado. La migración a una arquitectura REST moderna se realizó para mejorar la escalabilidad, la flexibilidad y la facilidad de integración con otros sistemas.

### Primero el contrato con OpenAPI

El desarrollo de este servicio siguió un enfoque de "primero el contrato". La API se definió primero en un archivo de especificación de OpenAPI (`src/main/resources/payment-initiation-api.yaml`), que sirvió como contrato para los consumidores de la API. A partir de este archivo, se generaron las interfaces de la API y los DTO utilizando el complemento `openapi-generator-maven-plugin`.

### Arquitectura hexagonal

El código fuente está estructurado siguiendo los principios de la arquitectura hexagonal (también conocida como arquitectura de puertos y adaptadores). Esto separa el núcleo de la lógica de negocio de los detalles de la infraestructura, lo que hace que el código sea más fácil de mantener, probar y evolucionar. La estructura de paquetes refleja esta arquitectura:

*   `domain`: Contiene la lógica de negocio principal y los modelos de dominio.
*   `application`: Orquesta los casos de uso de la aplicación.
*   `infrastructure`: Contiene implementaciones de puertos, como controladores REST, repositorios de bases de datos y otros clientes de servicios externos.

## Cómo ejecutar localmente

### Prerrequisitos

*   Java 17
*   Maven 3.9 o superior
*   Una base de datos PostgreSQL en ejecución

### Pasos

1.  Configure las credenciales de la base de datos en `src/main/resources/application.properties`.
2.  Compile y ejecute la aplicación con Maven:

    ```bash
    mvn spring-boot:run
    ```

La aplicación estará disponible en `http://localhost:8080`.

## Cómo ejecutar con Docker

### Prerrequisitos

*   Docker
*   Docker Compose

### Pasos

1.  Desde la raíz del proyecto, ejecute el siguiente comando para construir y ejecutar la aplicación y la base de datos:

    ```bash
    docker-compose up -d
    ```

La aplicación estará disponible en `http://localhost:8080`.

## Colección de Postman

En el directorio `src/main/resources` se encuentra una colección de Postman llamada `Payment Initiation - PaymentOrder (BIAN).postman_collection.json`. Esta colección contiene ejemplos de solicitudes que se pueden utilizar para probar la funcionalidad del microservicio.

## Uso de la IA

Este proyecto se desarrolló con la ayuda de un asistente de IA. A continuación se muestra un resumen de cómo se utilizó la IA en las diferentes fases del desarrollo:

*   **Definición del Contrato OpenAPI:** Se utilizó IA para generar un borrador inicial de la especificación OpenAPI basado en un WSDL y ejemplos de request/response de un servicio SOAP legado. El resultado de esta interacción se puede encontrar en el archivo `ai/Contrato OpenAPI para Iniciación de Pagos.pdf`.

*   **Scaffolding de Arquitectura Hexagonal:** Se utilizó IA para generar la estructura de paquetes y las clases iniciales para la arquitectura hexagonal del proyecto. La conversación se puede encontrar en el siguiente enlace: [Scaffolding de Arquitectura Hexagonal](https://gemini.google.com/share/8dca1eced00f).

*   **Generación de Pruebas Unitarias:** Se utilizó IA para generar las pruebas unitarias para los casos de uso y la capa de dominio. La conversación se puede encontrar en el siguiente enlace: [Generación de Pruebas Unitarias](https://gemini.google.com/share/ce9cd22b5c6a).

*   **Generación de Documentación:** El asistente de IA analizó la estructura del proyecto, el `pom.xml`, el `Dockerfile` y el `docker-compose.yml` para generar la estructura completa de este archivo `README.md`.
