package com.soccerai.predictor.service;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BusinessException extends RuntimeException {

    private final String code;
    private final HttpStatus status;

    public BusinessException(String message, String code, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public static BusinessException predictionLocked() {
        return new BusinessException(
                "No se puede generar un pronóstico para un partido en vivo o finalizado.",
                "PREDICTION_LOCKED", HttpStatus.CONFLICT);
    }

    public static BusinessException matchCalculationNotAllowed() {
        return new BusinessException(
                "El cálculo del pronóstico no corresponde a los datos del partido proporcionados.",
                "MATCH_CALCULATION_NOT_ALLOWED", HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
