package com.soccerai.predictor.ai;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;

@Component
public class GeminiPredictionClient implements AiPredictionClient {

    private final ChatModel chatModel;
    private final ExecutorService aiExecutor;

    public GeminiPredictionClient(ChatModel chatModel, ExecutorService aiExecutor) {
        this.chatModel = chatModel;
        this.aiExecutor = aiExecutor;
    }

    @Override
    public String generatePredictionHtml(String teamA, String teamB, String stadium) {
        String systemPrompt = PredictionPrompt.render(teamA, teamB, stadium);
        try {
            return aiExecutor.submit(() -> chatModel.chat(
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
}
