package com.soccerai.predictor.mapper;

import com.soccerai.predictor.domain.Prediction;
import com.soccerai.predictor.web.dto.PredictionDtos.PredictionResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PredictionMapper {

    PredictionResponse toResponse(Prediction prediction);
}
