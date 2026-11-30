# Sistema de Chat en Tiempo Real

Backend de mensajería en tiempo real desarrollado con Java y Spring Boot: conversaciones privadas y salas de chat mediante WebSocket, con autenticación JWT y persistencia de datos en MySQL.

> Proyecto en desarrollo. Se desarrolla progresivamente como proyecto de portfolio.

## Tecnologías utilizadas

- Java 21, Spring Boot, Maven
- Spring Web, Spring Data JPA, Spring Security (JWT), Spring WebSocket (STOMP)
- MySQL, Flyway
- JUnit 5, Mockito, Testcontainers
- Docker y Docker Compose

## Estructura del proyecto

Arquitectura por capas. Todo el código se encuentra dentro del paquete io.github.aaronmarek.realtimechat:

|Paquete|Responsabilidad|
|---|---|
|config|Clases de configuración de Spring (beans, OpenAPI, CORS...)|
|security|Configuración de Spring Security, gestión de JWT y filtros de seguridad|
|websocket|Configuración de STOMP/WebSocket, interceptores y listeners de eventos de conexión|
|controller|Controladores REST: reciben las peticiones, delegan en los servicios y devuelven DTOs|
|service|Lógica de negocio y gestión de transacciones|
|repository|Acceso a datos (Spring Data JPA)|
|entity|Entidades JPA mapeadas con las tablas de la base de datos|
|dto|Objetos de petición y respuesta expuestos por la API|
|mapper|Conversión entre entidades y DTOs|
|exception|Excepciones personalizadas y gestión global de errores|

Las migraciones de la base de datos (Flyway) se almacenan en src/main/resources/db/migration y los diagramas del proyecto en docs/.

## Hoja de ruta

- [x] Fase 1: configuración inicial del proyecto
- [ ] Fase 2: base de datos y persistencia
- [ ] Fase 3: usuarios y autenticación
- [ ] Fase 4: API REST
- [ ] Fase 5: comunicación en tiempo real
- [ ] Fase 6: presencia de usuarios y notificaciones
- [ ] Fase 7: seguridad y robustez
- [ ] Fase 8: pruebas y testing
- [ ] Fase 9: Docker y despliegue local
- [ ] Fase 10: documentación y portfolio