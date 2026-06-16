package com.gzasc.appDemo.service.impl;

import com.gzasc.appDemo.dao.ChromaEmbeddingStorage;
import com.gzasc.appDemo.service.ChromaService;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChromaServiceImpl implements ChromaService {

    private final ChromaEmbeddingStorage chromaEmbeddingStorage;
    private final EmbeddingModel embeddingModel;
    private int maxResults;
    private int maxDisplay;

    public ChromaServiceImpl(
        ChromaEmbeddingStorage chromaEmbeddingStorage,
        EmbeddingModel embeddingModel,
        @Value("${chroma.search.max-results:20}") int maxResults,
        @Value("${chroma.search.max-display:100}") int maxDisplay
    ) {
        this.chromaEmbeddingStorage = chromaEmbeddingStorage;
        this.embeddingModel = embeddingModel;
        this.maxResults = maxResults;
        this.maxDisplay = maxDisplay;
    }

    @Override
    public List<ChromaEmbeddingStorage.ChromaEntry> searchSimilar(String query) {
        return searchSimilar(query, maxResults);
    }

    @Override
    public List<ChromaEmbeddingStorage.ChromaEntry> searchSimilar(String query, int maxResults) {
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
            .queryEmbedding(queryEmbedding)
            .maxResults(maxResults)
            .build();
        EmbeddingSearchResult<TextSegment> result = chromaEmbeddingStorage.search(request);
        return result.matches().stream()
            .map(m -> {
                TextSegment seg = m.embedded();
                String meta = seg != null && seg.metadata() != null ? seg.metadata().toString() : "";
                String doc = seg != null ? seg.text() : "";
                return new ChromaEmbeddingStorage.ChromaEntry(m.embeddingId(), doc, meta, String.format("%.4f", m.score()));
            })
            .toList();
    }

    @Override
    public List<ChromaEmbeddingStorage.ChromaEntry> getAll() {
        List<ChromaEmbeddingStorage.ChromaEntry> entries = chromaEmbeddingStorage.getEntries(maxDisplay);
        if (!entries.isEmpty()) return entries;
        Embedding queryEmbedding = embeddingModel.embed("内容").content();
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
            .queryEmbedding(queryEmbedding)
            .maxResults(maxDisplay)
            .build();
        EmbeddingSearchResult<TextSegment> result = chromaEmbeddingStorage.search(request);
        return result.matches().stream()
            .map(m -> {
                TextSegment seg = m.embedded();
                String meta = seg != null && seg.metadata() != null ? seg.metadata().toString() : "";
                String doc = seg != null ? seg.text() : "";
                return new ChromaEmbeddingStorage.ChromaEntry(m.embeddingId(), doc, meta, String.format("%.4f", m.score()));
            })
            .toList();
    }

    @Override
    public void removeByIds(List<String> ids) {
        chromaEmbeddingStorage.removeByIds(ids);
    }

    @Override
    public void removeAll() {
        chromaEmbeddingStorage.removeAll();
    }

    @Override
    public int getMaxResults() {
        return maxResults;
    }

    @Override
    public void setMaxResults(int maxResults) {
        this.maxResults = maxResults;
    }

    @Override
    public int getMaxDisplay() {
        return maxDisplay;
    }

    @Override
    public void setMaxDisplay(int maxDisplay) {
        this.maxDisplay = maxDisplay;
    }
}
