# Modelo de datos

Modelo relacional (MySQL 8.4) gestionado mediante migraciones de Flyway. Las tablas utilizan nombres en plural con formato `snake_case` y las marcas de tiempo se almacenan en UTC como `DATETIME(6)`.

```mermaid
erDiagram
    USERS ||--o{ MESSAGES : sends
    CONVERSATIONS ||--o{ MESSAGES : contains
    USERS ||--o{ CONVERSATION_PARTICIPANTS : participates
    CONVERSATIONS ||--o{ CONVERSATION_PARTICIPANTS : has
    MESSAGES |o--o{ CONVERSATION_PARTICIPANTS : "last read by"

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        varchar display_name
        varchar bio
        datetime last_seen_at
        datetime created_at
    }
    CONVERSATIONS {
        bigint id PK
        varchar type "DIRECT or ROOM"
        varchar name "ROOM only"
        varchar direct_key UK "DIRECT only"
        datetime created_at
    }
    CONVERSATION_PARTICIPANTS {
        bigint id PK
        bigint conversation_id FK
        bigint user_id FK
        varchar role "OWNER or MEMBER"
        datetime joined_at
        bigint last_read_message_id FK
    }
    MESSAGES {
        bigint id PK
        bigint conversation_id FK
        bigint sender_id FK
        varchar content
        datetime created_at
    }
```

## Tablas

| Tabla | Propósito |
|---|---|
| `users` | Usuarios registrados y su información básica de perfil. |
| `conversations` | Un espacio de chat: una conversación privada (`DIRECT`) o una sala de chat (`ROOM`). |
| `conversation_participants` | Usuarios que pertenecen a cada conversación, su rol y su posición de lectura. |
| `messages` | Todos los mensajes enviados, siempre dentro de una conversación. |

## Reglas de integridad

- Las conversaciones `DIRECT` no tienen `name`, tienen un `direct_key` y exactamente 2 participantes (comprobado por la capa de servicio).
- Las conversaciones `ROOM` requieren un `name` y no tienen `direct_key`.
- Un usuario solo puede aparecer una vez por conversación: `(conversation_id, user_id)` es único.
- `username` y `email` son únicos y no distinguen entre mayúsculas y minúsculas (intercalación predeterminada de MySQL).

## Decisiones de diseño

- **Conversaciones unificadas:** los chats privados y las salas comparten las mismas tablas, por lo que existe una única tabla de mensajes y un único flujo de código para enviar mensajes y consultar el historial.
- **Un chat privado por cada pareja de usuarios:** `direct_key` almacena `smallerUserId:largerUserId` (por ejemplo, `12:57`) y es único, por lo que la propia base de datos impide la creación de chats privados duplicados. Su valor es `NULL` en las salas.
- **Seguimiento de lectura mediante cursor:** `last_read_message_id` marca el último mensaje que ha leído un participante. Los contadores de mensajes no leídos y las confirmaciones de lectura se calculan a partir de este valor, sin necesidad de crear una fila por cada mensaje y destinatario.
- **El estado en línea no se almacena:** la presencia depende de las sesiones WebSocket activas y podría quedar desactualizada después de un fallo, por lo que se controla en memoria. Solo se persiste `last_seen_at`.
- **Paginación del historial:** los mensajes se consultan por páginas mediante `id` (`id < :beforeId ORDER BY id DESC LIMIT n`), con el soporte de un índice sobre (`conversation_id`, `id`).
- **Funcionalidades aplazadas intencionadamente:** las notificaciones y suscripciones push (fase 6), así como los identificadores de mensajes generados por el cliente para permitir reintentos de envío seguros (fase 5). Cada una se implementará mediante una nueva migración de Flyway.