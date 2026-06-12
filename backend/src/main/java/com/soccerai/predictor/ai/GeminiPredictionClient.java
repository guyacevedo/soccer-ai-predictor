package com.soccerai.predictor.ai;

import com.soccerai.predictor.config.AppProperties;
import com.soccerai.predictor.service.BusinessException;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;

@Component
public class GeminiPredictionClient implements AiPredictionClient {

    private final AppProperties properties;
    private final ExecutorService aiExecutor;
    private volatile ChatModel chatModel;

    public GeminiPredictionClient(AppProperties properties, ExecutorService aiExecutor) {
        this.properties = properties;
        this.aiExecutor = aiExecutor;
    }

    @Override
    public String generatePredictionHtml(String teamA, String teamB, String stadium) {
        ChatModel model = resolveModel();
        String systemPrompt = PredictionPrompt.render(teamA, teamB, stadium);
        try {
            return aiExecutor.submit(() -> model.chat(
                            SystemMessage.from(systemPrompt),
                            UserMessage.from("Genera el pronóstico del partido siguiendo las instrucciones del sistema."))
                    .aiMessage().text()).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Llamada a la IA interrumpida", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Fallo en la llamada al modelo de IA", e.getCause());
        }
    }

    private ChatModel resolveModel() {
        String apiKey = properties.ai().geminiApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new BusinessException("El servicio de IA no está configurado (falta GEMINI_API_KEY).",
                    "AI_NOT_CONFIGURED", HttpStatus.SERVICE_UNAVAILABLE);
        }
        ChatModel model = chatModel;
        if (model == null) {
            synchronized (this) {
                if (chatModel == null) {
                    chatModel = GoogleAiGeminiChatModel.builder()
                            .apiKey(apiKey)
                            .modelName(properties.ai().modelName())
                            .temperature(0.4)
                            .build();
                }
                model = chatModel;
            }
        }
        return model;
    }
}
