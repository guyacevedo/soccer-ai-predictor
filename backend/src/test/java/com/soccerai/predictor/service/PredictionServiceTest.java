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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PredictionServiceTest {

    @Mock
    private AiPredictionClient aiPredictionClient;
    @Mock
    private PredictionRepository predictionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PredictionMapper predictionMapper;

    @InjectMocks
    private PredictionService predictionService;

    @Test
    void generateReturnsPredictionWhenMatchIsScheduled() {
        // Arrange
        var request = new PredictionRequest("Real Madrid", "Barcelona", "Santiago Bernabéu", MatchStatus.SCHEDULED);
        var user = User.builder().id(UUID.randomUUID()).email("user@test.com").build();
        var saved = Prediction.builder().id(UUID.randomUUID()).user(user)
                .teamA("Real Madrid").teamB("Barcelona").stadium("Santiago Bernabéu")
                .htmlResult("<h2>ok</h2>").build();
        var expected = new PredictionResponse(saved.getId(), "Real Madrid", "Barcelona",
                "Santiago Bernabéu", "<h2>ok</h2>", Instant.now());
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(aiPredictionClient.generatePredictionHtml("Real Madrid", "Barcelona", "Santiago Bernabéu"))
                .thenReturn("<h2>ok</h2>");
        when(predictionRepository.save(any(Prediction.class))).thenReturn(saved);
        when(predictionMapper.toResponse(saved)).thenReturn(expected);

        // Act
        var result = predictionService.generate("user@test.com", request);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(predictionRepository).save(any(Prediction.class));
    }

    @Test
    void generateThrowsPredictionLockedWhenMatchIsLive() {
        // Arrange
        var request = new PredictionRequest("Real Madrid", "Barcelona", "Santiago Bernabéu", MatchStatus.LIVE);

        // Act + Assert
        assertThatThrownBy(() -> predictionService.generate("user@test.com", request))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo("PREDICTION_LOCKED");
        verify(aiPredictionClient, never()).generatePredictionHtml(any(), any(), any());
    }

    @Test
    void generateThrowsPredictionLockedWhenMatchIsFinished() {
        // Arrange
        var request = new PredictionRequest("Real Madrid", "Barcelona", "Santiago Bernabéu", MatchStatus.FINISHED);

        // Act + Assert
        assertThatThrownBy(() -> predictionService.generate("user@test.com", request))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo("PREDICTION_LOCKED");
    }

    @Test
    void generateThrowsMatchCalculationNotAllowedWhenTeamsAreEqual() {
        // Arrange
        var request = new PredictionRequest("Real Madrid", "real madrid ", "Santiago Bernabéu", null);

        // Act + Assert
        assertThatThrownBy(() -> predictionService.generate("user@test.com", request))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo("MATCH_CALCULATION_NOT_ALLOWED");
        verify(aiPredictionClient, never()).generatePredictionHtml(any(), any(), any());
    }
}
