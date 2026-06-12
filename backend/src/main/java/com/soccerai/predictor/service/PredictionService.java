package com.soccerai.predictor.service;

import com.soccerai.predictor.ai.AiPredictionClient;
import com.soccerai.predictor.domain.MatchStatus;
import com.soccerai.predictor.domain.Prediction;
import com.soccerai.predictor.domain.User;
import com.soccerai.predictor.mapper.PredictionMapper;
import com.soccerai.predictor.repository.PredictionRepository;
import com.soccerai.predictor.repository.UserRepository;
import com.soccerai.predictor.web.dto.PredictionDtos.PredictionRequest;
import com.soccerai.predictor.web.dto.PredictionDtos.PredictionResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PredictionService {

    private final AiPredictionClient aiPredictionClient;
    private final PredictionRepository predictionRepository;
    private final UserRepository userRepository;
    private final PredictionMapper predictionMapper;

    @Transactional
    @CircuitBreaker(name = "aiPrediction")
    @RateLimiter(name = "aiPrediction")
    public PredictionResponse generate(String userEmail, PredictionRequest request) {
        validate(request);
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado.",
                        "USER_NOT_FOUND", HttpStatus.UNAUTHORIZED));

        String html = aiPredictionClient.generatePredictionHtml(
                request.teamA().trim(), request.teamB().trim(), request.stadium().trim());

        Prediction prediction = predictionRepository.save(Prediction.builder()
                .user(user)
                .teamA(request.teamA().trim())
                .teamB(request.teamB().trim())
                .stadium(request.stadium().trim())
                .matchStatus(request.statusOrDefault())
                .htmlResult(html)
                .build());
        return predictionMapper.toResponse(prediction);
    }

    @Transactional(readOnly = true)
    public List<PredictionResponse> history(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .map(user -> predictionRepository.findByUserIdOrderByCreatedAtDesc(user.getId()))
                .orElse(List.of())
                .stream()
                .map(predictionMapper::toResponse)
                .toList();
    }

    private void validate(PredictionRequest request) {
        if (request.statusOrDefault() != MatchStatus.SCHEDULED) {
            throw BusinessException.predictionLocked();
        }
        if (request.teamA().trim().equalsIgnoreCase(request.teamB().trim())) {
            throw BusinessException.matchCalculationNotAllowed();
        }
    }
}
