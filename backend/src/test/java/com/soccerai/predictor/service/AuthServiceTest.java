package com.soccerai.predictor.service;

import com.soccerai.predictor.domain.AuthToken;
import com.soccerai.predictor.domain.User;
import com.soccerai.predictor.repository.AuthTokenRepository;
import com.soccerai.predictor.repository.UserRepository;
import com.soccerai.predictor.security.JwtService;
import com.soccerai.predictor.web.dto.AuthDtos.LoginRequest;
import com.soccerai.predictor.web.dto.AuthDtos.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private AuthTokenRepository authTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerCreatesUserAndPersistsToken() {
        // Arrange
        var request = new RegisterRequest("new@test.com", "password123");
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("bcrypt-hash");
        when(jwtService.generateToken("new@test.com", "USER")).thenReturn("jwt-token");
        when(jwtService.hashToken("jwt-token")).thenReturn("hash");
        when(jwtService.getExpiration()).thenReturn(Duration.ofMinutes(60));

        // Act
        var response = authService.register(request);

        // Assert
        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.role()).isEqualTo("USER");
        verify(userRepository).save(any(User.class));
        verify(authTokenRepository).save(any(AuthToken.class));
    }

    @Test
    void registerThrowsWhenEmailAlreadyExists() {
        // Arrange
        var request = new RegisterRequest("dup@test.com", "password123");
        when(userRepository.existsByEmail("dup@test.com")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo("EMAIL_ALREADY_REGISTERED");
    }

    @Test
    void loginThrowsWhenPasswordDoesNotMatch() {
        // Arrange
        var request = new LoginRequest("user@test.com", "wrong");
        var user = User.builder().id(UUID.randomUUID()).email("user@test.com").password("hash").build();
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        // Act + Assert
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo("INVALID_CREDENTIALS");
    }

    @Test
    void logoutRevokesAllUserTokens() {
        // Arrange
        var user = User.builder().id(UUID.randomUUID()).email("user@test.com").build();
        lenient().when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));

        // Act
        authService.logout("user@test.com");

        // Assert
        verify(authTokenRepository).revokeAllByUserId(user.getId());
    }
}
