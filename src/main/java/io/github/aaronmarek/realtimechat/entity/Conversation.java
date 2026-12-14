package io.github.aaronmarek.realtimechat.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "conversations")
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private ConversationType type;

    @Column(length = 100)
    private String name;

    @Column(length = 41)
    private String directKey;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /** Requerido por JPA. No debe utilizarse en el código de la aplicación. */
    protected Conversation() {
    }

    private Conversation(ConversationType type, String name, String directKey) {
        this.type = type;
        this.name = name;
        this.directKey = directKey;
    }

    /** Chat privado entre dos usuarios diferentes. */
    public static Conversation direct(long userIdA, long userIdB) {
        if (userIdA == userIdB) {
            throw new IllegalArgumentException("A direct conversation needs two different users");
        }
        String directKey = Math.min(userIdA, userIdB) + ":" + Math.max(userIdA, userIdB);
        return new Conversation(ConversationType.DIRECT, null, directKey);
    }

    /** Sala de chat con un nombre. */
    public static Conversation room(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A room needs a name");
        }
        return new Conversation(ConversationType.ROOM, name.trim(), null);
    }

    public Long getId() {
        return id;
    }

    public ConversationType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getDirectKey() {
        return directKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}