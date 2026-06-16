package com.gzasc.appDemo.dao.impl;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gzasc.appDemo.dao.ChromaEmbeddingStorage;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.chroma.ChromaApiVersion;
import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ChromaEmbddingStorageImpl implements ChromaEmbeddingStorage {

    private final ChromaEmbeddingStore delegate;
    private final EmbeddingModel embeddingModel;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private final String tenant;
    private final String database;
    private final String collectionName;
    private String collectionId;
    private final int removeAllBatchSize;

    public ChromaEmbddingStorageImpl(
        @Value("${chroma.base-url}") String baseUrl,
        @Value("${chroma.tenant:default_tenant}") String tenant,
        @Value("${chroma.database:default_database}") String database,
        @Value("${chroma.collection-name}") String collectionName,
        @Value("${chroma.search.remove-all-batch-size:10000}") int removeAllBatchSize,
        EmbeddingModel embeddingModel
    ) {
        this.delegate = ChromaEmbeddingStore.builder()
            .apiVersion(ChromaApiVersion.V2)
            .baseUrl(baseUrl)
            .collectionName(collectionName)
            .tenantName(tenant)
            .databaseName(database)
            .build();
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
        this.objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.tenant = tenant;
        this.database = database;
        this.collectionName = collectionName;
        this.removeAllBatchSize = removeAllBatchSize;
        this.embeddingModel = embeddingModel;
    }

    @PostConstruct
    public void init() {
        try {
            ensureTenant();
            ensureDatabase();
            ensureCollection();
        } catch (Exception e) {
            System.out.println("Chroma初始化: " + e.getMessage());
        }
    }

    private void ensureTenant() throws Exception {
        URI uri = URI.create(baseUrl + "/api/v2/tenants/" + tenant);
        HttpRequest getReq = HttpRequest.newBuilder(uri).GET().timeout(Duration.ofSeconds(5)).build();
        HttpResponse<String> res = httpClient.send(getReq, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() == 200) return;
        HttpRequest postReq = HttpRequest.newBuilder(URI.create(baseUrl + "/api/v2/tenants"))
            .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"" + tenant + "\"}"))
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(5))
            .build();
        httpClient.send(postReq, HttpResponse.BodyHandlers.ofString());
    }

    private void ensureDatabase() throws Exception {
        URI uri = URI.create(baseUrl + "/api/v2/tenants/" + tenant + "/databases/" + database);
        HttpRequest getReq = HttpRequest.newBuilder(uri).GET().timeout(Duration.ofSeconds(5)).build();
        HttpResponse<String> res = httpClient.send(getReq, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() == 200) return;
        HttpRequest postReq = HttpRequest.newBuilder(URI.create(baseUrl + "/api/v2/tenants/" + tenant + "/databases"))
            .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"" + database + "\"}"))
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(5))
            .build();
        httpClient.send(postReq, HttpResponse.BodyHandlers.ofString());
    }

    private void ensureCollection() throws Exception {
        URI uri = URI.create(baseUrl + "/api/v2/tenants/" + tenant + "/databases/" + database + "/collections/" + collectionName);
        HttpRequest getReq = HttpRequest.newBuilder(uri).GET().timeout(Duration.ofSeconds(5)).build();
        HttpResponse<String> getRes = httpClient.send(getReq, HttpResponse.BodyHandlers.ofString());
        if (getRes.statusCode() == 200) {
            JsonNode node = objectMapper.readTree(getRes.body());
            collectionId = node.has("id") ? node.get("id").asText() : null;
            return;
        }
        URI createUri = URI.create(baseUrl + "/api/v2/tenants/" + tenant + "/databases/" + database + "/collections");
        String body = objectMapper.writeValueAsString(Map.of("name", collectionName));
        HttpRequest postReq = HttpRequest.newBuilder(createUri)
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(5))
            .build();
        HttpResponse<String> postRes = httpClient.send(postReq, HttpResponse.BodyHandlers.ofString());
        if (postRes.statusCode() == 200) {
            JsonNode node = objectMapper.readTree(postRes.body());
            collectionId = node.has("id") ? node.get("id").asText() : null;
        }
    }

    @Override
    public String add(Embedding embedding) {
        return delegate.add(embedding);
    }

    @Override
    public void add(String id, Embedding embedding) {
        delegate.add(id, embedding);
    }

    @Override
    public String add(Embedding embedding, TextSegment textSegment) {
        return delegate.add(embedding, textSegment);
    }

    @Override
    public List<String> addAll(List<Embedding> embeddings) {
        return delegate.addAll(embeddings);
    }

    @Override
    public void addAll(List<String> ids, List<Embedding> embeddings, List<TextSegment> textSegments) {
        delegate.addAll(ids, embeddings, textSegments);
    }

    @Override
    public EmbeddingSearchResult<TextSegment> search(EmbeddingSearchRequest request) {
        return delegate.search(request);
    }

    @Override
    public List<ChromaEntry> getEntries(int limit) {
        try {
            if (collectionId == null) {
                findCollectionId();
                if (collectionId == null) return List.of();
            }
            return fetchEntries(collectionId, limit);
        } catch (Exception e) {
            System.out.println("读取Chroma失败: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace(System.out);
            return List.of();
        }
    }

    @Override
    public void removeByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        try {
            if (collectionId == null) findCollectionId();
            if (collectionId == null) return;
            URI uri = URI.create(baseUrl + "/api/v2/tenants/" + tenant + "/databases/" + database + "/collections/" + collectionId + "/delete");
            String body = objectMapper.writeValueAsString(Map.of("ids", ids));
            HttpRequest req = HttpRequest.newBuilder(uri)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .build();
            HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            System.out.println("removeByIds status: " + res.statusCode() + " 删除 " + ids.size() + " 条");
        } catch (Exception e) {
            throw new RuntimeException("删除Chroma条目失败", e);
        }
    }

    @Override
    public void removeAll() {
        try {
            Embedding queryEmbedding = embeddingModel.embed("内容").content();
            EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(removeAllBatchSize)
                .build();
            EmbeddingSearchResult<TextSegment> result = delegate.search(searchRequest);
            List<String> ids = result.matches().stream()
                .map(m -> m.embeddingId())
                .filter(id -> id != null && !id.isEmpty())
                .toList();
            if (ids.isEmpty()) {
                System.out.println("removeAll: 没有条目需要删除");
                return;
            }
            removeByIds(ids);
            System.out.println("removeAll 完成");
        } catch (Exception e) {
            throw new RuntimeException("清空Chroma失败", e);
        }
    }

    private synchronized void findCollectionId() {
        try {
            URI uri = URI.create(baseUrl + "/api/v2/tenants/" + tenant + "/databases/" + database + "/collections/" + collectionName);
            HttpRequest request = HttpRequest.newBuilder(uri).GET().timeout(Duration.ofSeconds(5)).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return;
            JsonNode node = objectMapper.readTree(response.body());
            collectionId = node.has("id") ? node.get("id").asText() : null;
        } catch (Exception e) {
            System.out.println("查找Chroma集合失败: " + e.getMessage());
        }
    }

    private List<ChromaEntry> fetchEntries(String idOrName, int limit) throws Exception {
        if (collectionId == null) findCollectionId();
        String pathId = (collectionId != null) ? collectionId : collectionName;
        URI uri = URI.create(baseUrl + "/api/v2/tenants/" + tenant + "/databases/" + database + "/collections/" + pathId + "/get");
        Map<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("ids", null);
        bodyMap.put("limit", limit);
        bodyMap.put("offset", 0);
        bodyMap.put("include", List.of("documents", "metadatas"));
        String body = objectMapper.writeValueAsString(bodyMap);
        HttpRequest request = HttpRequest.newBuilder(uri)
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(5))
            .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.out.println("fetchEntries HTTP " + response.statusCode() + " for " + pathId + ": " + response.body());
            return List.of();
        }

        String raw = response.body();
        if (raw.length() > 0) {
            System.out.println("Chroma /get 响应(前300字): " + raw.substring(0, Math.min(300, raw.length())));
        }
        JsonNode root = objectMapper.readTree(raw);
        if (root.has("data")) root = root.get("data");
        if (root.has("result")) root = root.get("result");

        JsonNode idsNode = root.get("ids");
        JsonNode docsNode = root.get("documents");
        JsonNode metasNode = root.get("metadatas");
        if (idsNode == null || !idsNode.isArray() || idsNode.size() == 0) {
            System.out.println("Chroma /get 返回空数据");
            return List.of();
        }

        List<ChromaEntry> entries = new ArrayList<>();
        for (int i = 0; i < idsNode.size(); i++) {
            String id = idsNode.get(i).asText();
            String doc = "";
            if (docsNode != null && docsNode.isArray() && i < docsNode.size() && !docsNode.get(i).isNull()) {
                JsonNode d = docsNode.get(i);
                doc = d.isArray() ? (d.size() > 0 && !d.get(0).isNull() ? d.get(0).asText() : "") : d.asText();
            }
            String meta = "";
            if (metasNode != null && metasNode.isArray() && i < metasNode.size() && !metasNode.get(i).isNull()) {
                JsonNode m = metasNode.get(i);
                meta = objectMapper.writeValueAsString(m.isArray() ? m.get(0) : m);
            }
            entries.add(new ChromaEntry(id, doc, meta, ""));
        }
        return entries;
    }
}
