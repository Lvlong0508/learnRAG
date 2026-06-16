package com.gzasc.appDemo.dao;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;

import java.util.List;

public interface ChromaEmbeddingStorage extends EmbeddingStore<TextSegment> {

    record ChromaEntry(String id, String document, String metadata, String score) {}

    List<ChromaEntry> getEntries(int limit);

    void removeByIds(List<String> ids);
}
