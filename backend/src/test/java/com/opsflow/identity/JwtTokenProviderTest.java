package com.opsflow.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtTokenProviderTest {

    private static final String SECRET =
            "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        provider = new JwtTokenProvider();
        ReflectionTestUtils.setField(provider, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(provider, "jwtExpirationMs", 60_000L);
        ReflectionTestUtils.setField(provider, "refreshExpirationMs", 120_000L);
    }

    @Test
    void signedTokenIsStillAccepted() {
        User user = User.builder().username("alice").build();
        String token = provider.generateRefreshToken(user);

        assertThat(provider.validateToken(token)).isTrue();
        assertThat(provider.getUsernameFromToken(token)).isEqualTo("alice");
    }

    @Test
    void encryptedTokenShapeIsRejectedBeforeParsing() {
        String jweShaped = "eyJhbGciOiJSU0EtT0FFUCIsImVuYyI6IkEyNTZHQ00iLCJ6aXAiOiJERUYifQ.a.b.c.d";

        assertThat(provider.validateToken(jweShaped)).isFalse();
        assertThatThrownBy(() -> provider.getUsernameFromToken(jweShaped))
                .isInstanceOf(MalformedJwtException.class);
    }

    @Test
    void nullAndMalformedTokensAreRejected() {
        assertThat(provider.validateToken(null)).isFalse();
        assertThat(provider.validateToken("not-a-token")).isFalse();
    }
}
