package io.github.aaronmarek.realtimechat.repository;

import io.github.aaronmarek.realtimechat.entity.User;
import io.github.aaronmarek.realtimechat.support.MySqlTestContainer;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Clase base para las pruebas de persistencia: MySQL real (Testcontainers),
 * esquema creado por Flyway y cada prueba ejecutada dentro de una transaccion
 * que se revierte al finalizar.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
abstract class AbstractRepositoryTest {

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        MySqlTestContainer.register(registry);
    }

    @Autowired
    protected UserRepository users;

    @Autowired
    protected ConversationRepository conversations;

    @Autowired
    protected ConversationParticipantRepository participants;

    @Autowired
    protected MessageRepository messages;

    @Autowired
    protected EntityManager em;

    protected User saveUser(String username) {
        return users.saveAndFlush(new User(username, username + "@example.com", "hash", username));
    }
}
