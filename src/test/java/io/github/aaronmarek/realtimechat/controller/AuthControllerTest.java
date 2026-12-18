package io.github.aaronmarek.realtimechat.controller;

import io.github.aaronmarek.realtimechat.entity.User;
import io.github.aaronmarek.realtimechat.repository.UserRepository;
import io.github.aaronmarek.realtimechat.support.AbstractWebIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Every test runs in a transaction that is rolled back, so tests never see each other's users. */
@Transactional
class AuthControllerTest extends AbstractWebIntegrationTest {

    private static final String REGISTER_PATH = "/api/auth/register";

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registersAUserAndNeverReturnsThePassword() throws Exception {
        register("alice", "alice@example.com", "secret-pass-123")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.displayName").value("alice"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void storesThePasswordAsABcryptHash() throws Exception {
        register("alice", "alice@example.com", "secret-pass-123")
                .andExpect(status().isCreated());

        User stored = users.findByUsername("alice").orElseThrow();
        assertThat(stored.getPasswordHash()).startsWith("$2");
        assertThat(passwordEncoder.matches("secret-pass-123", stored.getPasswordHash())).isTrue();
    }

    @Test
    void reportsEveryInvalidField() throws Exception {
        register("a b", "not-an-email", "short")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.username").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void rejectsADuplicatedUsernameIgnoringCase() throws Exception {
        register("alice", "alice@example.com", "secret-pass-123")
                .andExpect(status().isCreated());

        register("ALICE", "other@example.com", "secret-pass-123")
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Username already in use"));
    }

    @Test
    void rejectsADuplicatedEmail() throws Exception {
        register("alice", "alice@example.com", "secret-pass-123")
                .andExpect(status().isCreated());

        register("bob", "alice@example.com", "secret-pass-123")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Email already in use"));
    }

    private ResultActions register(String username, String email, String password) throws Exception {
        String body = """
                {"username": "%s", "email": "%s", "password": "%s"}
                """.formatted(username, email, password);
        return mockMvc.perform(post(REGISTER_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}