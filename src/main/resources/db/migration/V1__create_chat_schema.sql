-- V1: initial schema (see docs/data-model.md)

CREATE TABLE users (
                       id            BIGINT       NOT NULL AUTO_INCREMENT,
                       username      VARCHAR(30)  NOT NULL,
                       email         VARCHAR(255) NOT NULL,
                       password_hash VARCHAR(100) NOT NULL,
                       display_name  VARCHAR(50)  NOT NULL,
                       bio           VARCHAR(255) NULL,
                       last_seen_at  DATETIME(6)  NULL,
                       created_at    DATETIME(6)  NOT NULL,
                       CONSTRAINT pk_users PRIMARY KEY (id),
                       CONSTRAINT uq_users_username UNIQUE (username),
                       CONSTRAINT uq_users_email UNIQUE (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE conversations (
                               id         BIGINT       NOT NULL AUTO_INCREMENT,
                               type       VARCHAR(10)  NOT NULL,
                               name       VARCHAR(100) NULL,
                               direct_key VARCHAR(41)  NULL,
                               created_at DATETIME(6)  NOT NULL,
                               CONSTRAINT pk_conversations PRIMARY KEY (id),
                               CONSTRAINT uq_conversations_direct_key UNIQUE (direct_key),
                               CONSTRAINT ck_conversations_shape CHECK (
                                   (type = 'DIRECT' AND name IS NULL AND direct_key IS NOT NULL)
                                       OR (type = 'ROOM' AND name IS NOT NULL AND direct_key IS NULL)
                                   )
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE messages (
                          id              BIGINT        NOT NULL AUTO_INCREMENT,
                          conversation_id BIGINT        NOT NULL,
                          sender_id       BIGINT        NOT NULL,
                          content         VARCHAR(2000) NOT NULL,
                          created_at      DATETIME(6)   NOT NULL,
                          CONSTRAINT pk_messages PRIMARY KEY (id),
                          INDEX idx_messages_conversation_id_id (conversation_id, id),
                          CONSTRAINT fk_messages_conversation FOREIGN KEY (conversation_id) REFERENCES conversations (id),
                          CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE conversation_participants (
                                           id                   BIGINT      NOT NULL AUTO_INCREMENT,
                                           conversation_id      BIGINT      NOT NULL,
                                           user_id              BIGINT      NOT NULL,
                                           role                 VARCHAR(10) NOT NULL,
                                           joined_at            DATETIME(6) NOT NULL,
                                           last_read_message_id BIGINT      NULL,
                                           CONSTRAINT pk_conversation_participants PRIMARY KEY (id),
                                           CONSTRAINT uq_participants_conversation_user UNIQUE (conversation_id, user_id),
                                           CONSTRAINT ck_participants_role CHECK (role IN ('OWNER', 'MEMBER')),
                                           CONSTRAINT fk_participants_conversation FOREIGN KEY (conversation_id) REFERENCES conversations (id),
                                           CONSTRAINT fk_participants_user FOREIGN KEY (user_id) REFERENCES users (id),
                                           CONSTRAINT fk_participants_last_read FOREIGN KEY (last_read_message_id) REFERENCES messages (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;