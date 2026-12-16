package io.github.aaronmarek.realtimechat.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** JWT settings, bound from the app.security.jwt.* properties. */
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(String secret, long expirationMinutes) {
}