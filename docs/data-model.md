# Data model

Relational model (MySQL 8.4) managed with Flyway migrations. Tables use plural `snake_case` names and timestamps are stored in UTC as `DATETIME(6)`.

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

## Tables

| Table | Purpose |
|---|---|
| `users` | Registered users and their basic profile |
| `conversations` | A chat space: a private conversation (`DIRECT`) or a chat room (`ROOM`) |
| `conversation_participants` | Which users belong to which conversation, their role and read position |
| `messages` | Every message sent, always inside a conversation |

## Integrity rules

- `DIRECT` conversations have no `name`, have a `direct_key` and exactly 2 participants (checked by the service layer).
- `ROOM` conversations require a `name` and have no `direct_key`.
- A user can appear only once per conversation: `(conversation_id, user_id)` is unique.
- `username` and `email` are unique and case-insensitive (default MySQL collation).

## Design decisions

- **Unified conversations:** private chats and rooms share the same tables, so there is a single message table and a single code path for sending messages and reading history.
- **One private chat per "pair of" users:** `direct_key` stores `smallerUserId:largerUserId` (for example `12:57`) and is unique, so the database itself prevents duplicate private chats. It is `NULL` for rooms.
- **Read tracking by cursor:** `last_read_message_id` marks the last message a participant has read. Unread counters and read receipts are derived from it, without one row per message and recipient.
- **Online status is not stored:** presence depends on live WebSocket sessions and would go stale after a crash, so it is tracked in memory. Only `last_seen_at` is persisted.
- **History pagination:** messages are read in pages by `id` (`id < :beforeId ORDER BY id DESC LIMIT n`), supported by an index on (`conversation_id`, `id`).
- **Deferred on purpose:** notifications and push subscriptions (phase 6) and client-generated message ids for retry-safe sending (phase 5). Each one will be a new Flyway migration.