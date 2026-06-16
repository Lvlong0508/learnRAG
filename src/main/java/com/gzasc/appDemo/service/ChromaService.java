package com.gzasc.appDemo.service;

import com.gzasc.appDemo.dao.ChromaEmbeddingStorage;

import java.util.List;

public interface ChromaService {

    List<ChromaEmbeddingStorage.ChromaEntry> searchSimilar(String query);

    List<ChromaEmbeddingStorage.ChromaEntry> searchSimilar(String query, int maxResults);

    List<ChromaEmbeddingStorage.ChromaEntry> getAll();

    void removeByIds(List<String> ids);

    void removeAll();

    int getMaxResults();

    void setMaxResults(int maxResults);

    int getMaxDisplay();

    void setMaxDisplay(int maxDisplay);
}
