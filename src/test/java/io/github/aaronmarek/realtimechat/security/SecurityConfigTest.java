package io.github.aaronmarek.realtimechat.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import io.github.aaronmarek.realtimechat.support.MySqlTestContainer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigTest {

    private static final String PROTECTED_PATH = "/api/users/me";

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        MySqlTestContainer.register(registry);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Test
    void protectedEndpointsRejectRequestsWithoutToken() throws Exception {
        mockMvc.perform(get(PROTECTED_PATH))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsATokenSignedWithAnotherKey() throws Exception {
        JwtEncoder otherEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(new SecretKeySpec(
                "another-secret-key-with-at-least-32-bytes!!".getBytes(StandardCharsets.UTF_8), "HmacSHA256")));
        String forged = tokenWith(otherEncoder, Instant.now(), Instant.now().plusSeconds(60));

        mockMvc.perform(get(PROTECTED_PATH).header("Authorization", "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAnExpiredToken() throws Exception {
        String expired = tokenWith(jwtEncoder, Instant.now().minusSeconds(7200), Instant.now().minusSeconds(3600));

        mockMvc.perform(get(PROTECTED_PATH).header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void acceptsAValidToken() throws Exception {
        String valid = tokenWith(jwtEncoder, Instant.now(), Instant.now().plusSeconds(60));

        // There is no controller for this path yet, so 404 proves the request got past the security filter.
        mockMvc.perform(get(PROTECTED_PATH).header("Authorization", "Bearer " + valid))
                .andExpect(status().isNotFound());
    }

    private String tokenWith(JwtEncoder encoder, Instant issuedAt, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("1")
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
