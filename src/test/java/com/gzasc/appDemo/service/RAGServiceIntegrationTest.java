package com.gzasc.appDemo.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class RAGServiceIntegrationTest {

    @Autowired
    private RAGService ragService;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;

    @Test
    void inputStoresTestFileInChroma() {
        Path testFile = Path.of("testfile", "test1.txt");

        assertTrue(Files.exists(testFile));
        assertTrue(ragService.input(testFile.toString()));

        Embedding queryEmbedding = embeddingModel.embed("今天的天空").content();
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
            .queryEmbedding(queryEmbedding)
            .maxResults(1)
            .minScore(0.0)
            .build();

        assertFalse(embeddingStore.search(request).matches().isEmpty());
    }
}
