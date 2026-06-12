package com.soccerai.predictor.ai;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PredictionPromptTest {

    @Test
    void renderInjectsCurrentDateInSpanishFormatAndVariables() {
        // Arrange
        var today = LocalDate.of(2026, 6, 12);

        // Act
        String prompt = PredictionPrompt.render("Real Madrid", "Barcelona", "Santiago Bernabéu", today);

        // Assert
        assertThat(prompt)
                .contains("Hoy es 12 de junio de 2026.")
                .contains("en este año 2026.")
                .contains("Real Madrid (Local) vs. Barcelona (Visitante) en el estadio Santiago Bernabéu")
                .doesNotContain("{teamA}")
                .doesNotContain("{currentDate}")
                .doesNotContain("{currentYear}");
    }

    @Test
    void renderWithoutExplicitDateUsesToday() {
        // Arrange
        var expectedYear = String.valueOf(LocalDate.now().getYear());

        // Act
        String prompt = PredictionPrompt.render("A", "B", "C");

        // Assert
        assertThat(prompt).contains("en este año " + expectedYear + ".");
    }
}
