package io.github.aaronmarek.realtimechat.service;

import io.github.aaronmarek.realtimechat.dto.RegisterRequest;
import io.github.aaronmarek.realtimechat.dto.UserResponse;
import io.github.aaronmarek.realtimechat.entity.User;
import io.github.aaronmarek.realtimechat.exception.DuplicateResourceException;
import io.github.aaronmarek.realtimechat.mapper.UserMapper;
import io.github.aaronmarek.realtimechat.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (users.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Username already in use");
        }
        if (users.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already in use");
        }

        String displayName = StringUtils.hasText(request.displayName())
                ? request.displayName().trim()
                : request.username();
        User user = new User(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password()),
                displayName);

        try {
            return userMapper.toResponse(users.saveAndFlush(user));
        } catch (DataIntegrityViolationException e) {
            // Dos solicitudes simultaneas pueden superar las comprobaciones anteriores: las restricciones de la base de datos tienen la ultima palabra
            throw new DuplicateResourceException("Username or email already in use");
        }
    }
}
