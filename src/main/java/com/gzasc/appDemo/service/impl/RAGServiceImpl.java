package com.gzasc.appDemo.service.impl;

import com.gzasc.appDemo.service.RAGService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.poi.ApachePoiDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class RAGServiceImpl implements RAGService {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore embeddingStorage;

    public RAGServiceImpl(EmbeddingModel embeddingModel, EmbeddingStore embeddingStorage) {
        if (embeddingModel == null) {
            throw new NullPointerException("embeddingModel is null");
        } else if (embeddingStorage == null) {
            throw new NullPointerException("embeddingStorage is null");
        }
        this.embeddingModel = embeddingModel;
        this.embeddingStorage = embeddingStorage;
    }

    @Override
    public boolean input(String FilePath) {
        try {
            return ReadWithParserDocument(FilePath);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean ReadWithParserDocument(String FilePath) {
        try {
            Document document = loadDocument(FilePath);
            System.out.println(document.text());
            return SplitterWithStorageDocument(document);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private Document loadDocument(String FilePath) throws Exception {
        Path path = Path.of(FilePath);
        if (FilePath.toLowerCase().endsWith(".txt")) {
            return Document.from(Files.readString(path));
        }
        return FileSystemDocumentLoader.loadDocument(FilePath, new ApachePoiDocumentParser());
    }

    private boolean SplitterWithStorageDocument(Document document) {
        try {
            DocumentByParagraphSplitter documentSplitter = new DocumentByParagraphSplitter(300, 30);
            EmbeddingStoreIngestor.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStorage)
                .documentSplitter(documentSplitter)
                .build()
                .ingest(document);
            System.out.println("RAG ingest 完成");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }
}
