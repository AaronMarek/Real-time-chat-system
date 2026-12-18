package io.github.aaronmarek.realtimechat.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterRequestTest {

    @Test
    void toStringDoesNotRevealThePassword() {
        RegisterRequest request = new RegisterRequest("alice", "alice@example.com", "secret-pass-123", null);

        assertThat(request.toString()).doesNotContain("secret-pass-123");
    }
}