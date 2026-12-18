package io.github.aaronmarek.realtimechat.service;

import io.github.aaronmarek.realtimechat.dto.RegisterRequest;
import io.github.aaronmarek.realtimechat.dto.UserResponse;
import io.github.aaronmarek.realtimechat.entity.User;
import io.github.aaronmarek.realtimechat.exception.DuplicateResourceException;
import io.github.aaronmarek.realtimechat.mapper.UserMapper;
import io.github.aaronmarek.realtimechat.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository users;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(users, passwordEncoder, new UserMapper());
    }

    @Test
    void savesTheUserWithAnEncodedPasswordAndUsesTheUsernameAsDefaultDisplayName() {
        when(passwordEncoder.encode("secret-pass")).thenReturn("encoded-hash");
        when(users.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = authService.register(request(null));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("encoded-hash");
        assertThat(response.username()).isEqualTo("alice");
        assertThat(response.displayName()).isEqualTo("alice");
    }

    @Test
    void keepsTheDisplayNameWhenOneIsGiven() {
        when(passwordEncoder.encode(any())).thenReturn("encoded-hash");
        when(users.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = authService.register(request("  Alice W.  "));

        assertThat(response.displayName()).isEqualTo("Alice W.");
    }

    @Test
    void rejectsAUsernameAlreadyInUse() {
        when(users.existsByUsername("alice")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request(null)))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Username already in use");
        verify(users, never()).saveAndFlush(any(User.class));
    }

    @Test
    void rejectsAnEmailAlreadyInUse() {
        when(users.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request(null)))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already in use");
        verify(users, never()).saveAndFlush(any(User.class));
    }

    @Test
    void translatesAUniqueConstraintViolationIntoADuplicateError() {
        when(passwordEncoder.encode(any())).thenReturn("encoded-hash");
        when(users.saveAndFlush(any(User.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> authService.register(request(null)))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Username or email already in use");
    }

    private RegisterRequest request(String displayName) {
        return new RegisterRequest("alice", "alice@example.com", "secret-pass", displayName);
    }
}