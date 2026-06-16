package com.gzasc.appDemo.config;

import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QwenEmbeddingConfig {

    @Bean
    public EmbeddingModel qwenEmbeddingModel(
        @Value("${dashscope.embedding.api-key}") String apiKey,
        @Value("${dashscope.embedding.model-name}") String modelName
    ) {
        return QwenEmbeddingModel.builder()
            .apiKey(apiKey)
            .modelName(modelName)
            .build();
    }
}
