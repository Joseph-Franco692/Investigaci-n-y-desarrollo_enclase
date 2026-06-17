# Aplicación Repaso-Reactivo

Este proyecto expone endpoints REST en modalidades síncronas bloqueantes y reactivas no bloqueantes utilizando Spring Boot, WebFlux y R2DBC sobre una base de datos H2.

## Requisitos Previos
* Java 17 o superior.
* Maven 3.8+ o wrapper `./mvnw`.

## Instrucciones de Ejecución
1. Compile la aplicación empaquetando el artefacto ejecutable:
   ```bash
   mvn clean package
   ```
2. Inicie el servidor de la aplicación en el puerto local por defecto:
   ```bash
   mvn spring-boot:run
   ```

## Pruebas de Endpoints
- **Endpoint Bloqueante Tradicional**: `GET http://localhost:8080/api/bloqueante/productos`
- **Endpoint Reactivo Multielemento**: `GET http://localhost:8080/api/reactivo/productos`
- **Endpoint Reactivo Monoelemento**: `GET http://localhost:8080/api/reactivo/productos/1`

## Comparativa: Bloqueante vs Reactivo

| Característica | Bloqueante (`spring-boot-starter-web`) | Reactivo (`spring-boot-starter-webflux`) |
| :--- | :--- | :--- |
| **Modelo de Ejecución** | Síncrono. Un hilo por petición (Thread-per-request). | Asíncrono no bloqueante. Pocos hilos que manejan múltiples eventos (Event-Loop). |
| **Uso de Memoria** | Alto si hay muchas peticiones concurrentes esperando I/O (la memoria de cada hilo). | Bajo, la memoria no crece linealmente con las peticiones. |
| **Tipos de Retorno** | Colecciones clásicas (`List<T>`, `T`). | Publicadores reactivos (`Flux<T>`, `Mono<T>`). |
| **Servidor Subyacente** | Apache Tomcat. | Netty. |
| **Acceso a Datos** | Imperativo (JDBC / JPA bloqueante). En este caso simulado bloqueando R2DBC con `.block()`. | Declarativo Asíncrono (R2DBC). |
| **Contrapresión** | Inexistente (se acumula o falla la memoria si el cliente es lento). | Soportada nativamente (el cliente dicta el ritmo de producción de datos). |

## Starters Utilizados de Spring Boot
- `spring-boot-starter-web`: Infraestructura web síncrona clásica basada en Apache Tomcat.
- `spring-boot-starter-webflux`: Framework web reactivo asíncrono no bloqueante sobre Netty.
- `spring-boot-starter-data-r2dbc`: Abstracción de acceso reactivo a bases de datos relacionales.
- `io.r2dbc:r2dbc-h2`: Driver de persistencia asíncrona para el motor en memoria H2.
