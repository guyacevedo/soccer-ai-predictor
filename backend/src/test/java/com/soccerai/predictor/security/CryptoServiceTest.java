package com.soccerai.predictor.security;

import com.soccerai.predictor.config.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CryptoServiceTest {

    private CryptoService cryptoService;

    @BeforeEach
    void setUp() {
        var properties = new AppProperties(
                new AppProperties.Security("irrelevant", 60,
                        "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="),
                new AppProperties.Ai("", "gemini-2.5-flash"));
        cryptoService = new CryptoService(properties);
    }

    @Test
    void encryptThenDecryptReturnsOriginalPlaintext() {
        // Arrange
        String secret = "mi-api-key-súper-secreta";

        // Act
        String encrypted = cryptoService.encrypt(secret);
        String decrypted = cryptoService.decrypt(encrypted);

        // Assert
        assertThat(decrypted).isEqualTo(secret);
        assertThat(encrypted).isNotEqualTo(secret);
    }

    @Test
    void encryptProducesDifferentCiphertextEachTimeDueToRandomIv() {
        // Arrange
        String secret = "same-input";

        // Act
        String first = cryptoService.encrypt(secret);
        String second = cryptoService.encrypt(secret);

        // Assert
        assertThat(first).isNotEqualTo(second);
    }
}
