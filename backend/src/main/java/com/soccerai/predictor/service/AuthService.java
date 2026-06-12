package com.soccerai.predictor.service;

import com.soccerai.predictor.domain.AuthToken;
import com.soccerai.predictor.domain.User;
import com.soccerai.predictor.repository.AuthTokenRepository;
import com.soccerai.predictor.repository.UserRepository;
import com.soccerai.predictor.security.JwtService;
import com.soccerai.predictor.web.dto.AuthDtos.AuthResponse;
import com.soccerai.predictor.web.dto.AuthDtos.LoginRequest;
import com.soccerai.predictor.web.dto.AuthDtos.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AuthTokenRepository authTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("El correo ya está registrado.",
                    "EMAIL_ALREADY_REGISTERED", HttpStatus.CONFLICT);
        }
        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .build();
        userRepository.save(user);
        return issueToken(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .filter(found -> passwordEncoder.matches(request.password(), found.getPassword()))
                .orElseThrow(() -> new BusinessException("Credenciales inválidas.",
                        "INVALID_CREDENTIALS", HttpStatus.UNAUTHORIZED));
        return issueToken(user);
    }

    @Transactional
    public void logout(String email) {
        userRepository.findByEmail(email)
                .ifPresent(user -> authTokenRepository.revokeAllByUserId(user.getId()));
    }

    private AuthResponse issueToken(User user) {
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        authTokenRepository.save(AuthToken.builder()
                .tokenHash(jwtService.hashToken(token))
                .user(user)
                .expiresAt(Instant.now().plus(jwtService.getExpiration()))
                .build());
        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }
}
