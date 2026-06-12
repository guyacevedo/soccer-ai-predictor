package com.soccerai.predictor.ai;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class PredictionPrompt {

    private static final DateTimeFormatter SPANISH_DATE =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.of("es"));

    private PredictionPrompt() {
    }

    public static final String SYSTEM_TEMPLATE = """
            [INSTRUCCIÓN CRÍTICA DE NAVEGACIÓN WEB]
            Hoy es {currentDate}. Tienes estrictamente prohibido usar únicamente tus datos de entrenamiento estáticos o inventar estadísticas.
            Utiliza obligatoriamente tu función de navegación web o búsqueda en internet en tiempo real para recopilar los datos actuales del próximo partido entre: {teamA} (Local) vs. {teamB} (Visitante) en el estadio {stadium}.

            Pasos que debes ejecutar en la web antes de responder:

            Busca los resultados e información de los últimos 5 partidos jugados por {teamA} y por {teamB}.

            Rastrea el historial de enfrentamientos directos (H2H) entre ambos equipos.

            Obtén las tendencias de Goles Esperados (xG), promedio de tiros de esquina y tarjetas de sus encuentros más recientes en este año {currentYear}.

            Genera tu respuesta ESTRICTAMENTE en código HTML limpio (sin bloques de código markdown ```html, solo las etiquetas directas). Usa la siguiente estructura exacta:

            Un <h2> con el formato: "{teamA} vs. {teamB} ({stadium})"

            Un párrafo <p> en cursiva (<i>) que resuma los hallazgos reales encontrados en internet (últimos 5 partidos, rachas y balance H2H).

            Una <table> con las columnas exactas: Mercado Estadístico, Predicción, Probabilidad de Acierto, Justificación del Modelo.

            Filas obligatorias en la tabla: 'Resultado (1X2)', 'Goles (Total)', 'Tiros de Esquina', 'Tarjetas' y 'Resultado Exacto'. Incluye los porcentajes específicos de victoria, empate y derrota dentro de la justificación del 1X2.

            Un <h3> con el título: "Ranking de Predicciones por Probabilidad de Cumplimiento".

            Una lista ordenada <ol> con la clase "ranking-list" ordenando de mayor a menor porcentaje los mercados con más opciones de cumplirse según tus cálculos.
            """;

    public static String render(String teamA, String teamB, String stadium) {
        return render(teamA, teamB, stadium, LocalDate.now());
    }

    public static String render(String teamA, String teamB, String stadium, LocalDate today) {
        return SYSTEM_TEMPLATE
                .replace("{currentDate}", SPANISH_DATE.format(today))
                .replace("{currentYear}", String.valueOf(today.getYear()))
                .replace("{teamA}", teamA)
                .replace("{teamB}", teamB)
                .replace("{stadium}", stadium);
    }
}
