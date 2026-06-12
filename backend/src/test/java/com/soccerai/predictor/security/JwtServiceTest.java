package com.soccerai.predictor.security;

import com.soccerai.predictor.config.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        var properties = new AppProperties(
                new AppProperties.Security(
                        "test-secret-0123456789abcdef0123456789abcdef0123456789", 60,
                        "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="),
                new AppProperties.Ai("", "gemini-2.5-flash"));
        jwtService = new JwtService(properties);
    }

    @Test
    void generateTokenProducesParsableClaims() {
        // Arrange
        String subject = "user@test.com";

        // Act
        String token = jwtService.generateToken(subject, "USER");
        var claims = jwtService.parseToken(token);

        // Assert
        assertThat(claims).isPresent();
        assertThat(claims.get().getSubject()).isEqualTo(subject);
        assertThat(claims.get().get("role", String.class)).isEqualTo("USER");
    }

    @Test
    void parseTokenReturnsEmptyForTokenSignedWithAnotherKey() {
        // Arrange
        var otherProperties = new AppProperties(
                new AppProperties.Security(
                        "another-secret-0123456789abcdef0123456789abcdef012345", 60,
                        "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="),
                new AppProperties.Ai("", "gemini-2.5-flash"));
        String foreignToken = new JwtService(otherProperties).generateToken("user@test.com", "USER");

        // Act
        var claims = jwtService.parseToken(foreignToken);

        // Assert
        assertThat(claims).isEmpty();
    }

    @Test
    void hashTokenIsDeterministicAndHex() {
        // Arrange
        String token = "any-token";

        // Act
        String first = jwtService.hashToken(token);
        String second = jwtService.hashToken(token);

        // Assert
        assertThat(first).isEqualTo(second).hasSize(64).matches("[0-9a-f]+");
    }
}
