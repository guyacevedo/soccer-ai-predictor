package com.soccerai.predictor.web.dto;

import com.soccerai.predictor.domain.MatchStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class PredictionDtos {

    private PredictionDtos() {
    }

    public record PredictionRequest(
            @NotBlank @Size(max = 120) String teamA,
            @NotBlank @Size(max = 120) String teamB,
            @NotBlank @Size(max = 160) String stadium,
            MatchStatus matchStatus) {

        public MatchStatus statusOrDefault() {
            return matchStatus == null ? MatchStatus.SCHEDULED : matchStatus;
        }
    }

    public record PredictionResponse(
            UUID id,
            String teamA,
            String teamB,
            String stadium,
            String htmlResult,
            Instant createdAt) {
    }
}
