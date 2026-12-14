package io.github.aaronmarek.realtimechat.repository;

import io.github.aaronmarek.realtimechat.entity.Conversation;
import io.github.aaronmarek.realtimechat.entity.User;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversationRepositoryTest extends AbstractRepositoryTest {

    @Test
    void findsTheDirectConversationWhicheverUserComesFirst() {
        User alice = saveUser("alice");
        User bob = saveUser("bob");
        Conversation saved = conversations.saveAndFlush(Conversation.direct(alice.getId(), bob.getId()));

        String keyBuiltFromBobSide = Conversation.direct(bob.getId(), alice.getId()).getDirectKey();

        Conversation found = conversations.findByDirectKey(keyBuiltFromBobSide).orElseThrow();
        assertThat(found.getId()).isEqualTo(saved.getId());
    }

    @Test
    void rejectsASecondDirectConversationForTheSamePairOfUsers() {
        User alice = saveUser("alice");
        User bob = saveUser("bob");
        conversations.saveAndFlush(Conversation.direct(alice.getId(), bob.getId()));
        Conversation duplicated = Conversation.direct(bob.getId(), alice.getId());

        assertThatThrownBy(() -> conversations.saveAndFlush(duplicated))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void databaseRejectsAConversationWithAnInvalidShape() {
        // Native SQL on purpose: it skips the Conversation factories and talks straight to the schema.
        assertThatThrownBy(() -> em.createNativeQuery(
                        "INSERT INTO conversations (type, name, direct_key, created_at) "
                                + "VALUES ('DIRECT', 'oops', NULL, NOW(6))")
                .executeUpdate())
                .isInstanceOf(PersistenceException.class)
                .hasStackTraceContaining("ck_conversations_shape");
    }
}
