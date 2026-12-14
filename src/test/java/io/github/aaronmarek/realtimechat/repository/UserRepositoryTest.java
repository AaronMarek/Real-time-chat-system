package io.github.aaronmarek.realtimechat.repository;

import io.github.aaronmarek.realtimechat.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserRepositoryTest extends AbstractRepositoryTest {

    @Test
    void findsUserByUsernameIgnoringCase() {
        saveUser("alice");

        assertThat(users.findByUsername("ALICE")).isPresent();
    }

    @Test
    void tellsWhetherAnEmailIsAlreadyRegistered() {
        saveUser("alice");

        assertThat(users.existsByEmail("alice@example.com")).isTrue();
        assertThat(users.existsByEmail("bob@example.com")).isFalse();
    }

    @Test
    void rejectsADuplicatedUsername() {
        saveUser("alice");
        User duplicated = new User("alice", "other@example.com", "hash", "Other");

        assertThatThrownBy(() -> users.saveAndFlush(duplicated))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}