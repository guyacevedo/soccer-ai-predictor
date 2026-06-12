package com.soccerai.predictor.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class AiConfig {

    @Bean
    public ChatModel geminiChatModel(AppProperties properties) {
        return GoogleAiGeminiChatModel.builder()
                .apiKey(properties.ai().geminiApiKey())
                .modelName(properties.ai().modelName())
                .temperature(0.4)
                .build();
    }

    @Bean(destroyMethod = "close")
    public ExecutorService aiExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }
}
