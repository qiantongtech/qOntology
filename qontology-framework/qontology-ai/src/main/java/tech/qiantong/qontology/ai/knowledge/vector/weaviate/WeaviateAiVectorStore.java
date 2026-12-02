/*
 * This file is part of qOntology.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qOntology logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html
 */

package tech.qiantong.qontology.ai.knowledge.vector.weaviate;

import io.weaviate.client.WeaviateClient;
import io.weaviate.client.base.Result;
import io.weaviate.client.v1.batch.model.BatchDeleteResponse;
import io.weaviate.client.v1.filters.Operator;
import io.weaviate.client.v1.filters.WhereFilter;
import io.weaviate.client.v1.schema.model.Property;
import io.weaviate.client.v1.schema.model.WeaviateClass;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.weaviate.WeaviateVectorStore;
import org.springframework.ai.vectorstore.weaviate.WeaviateVectorStoreOptions;
import tech.qiantong.qontology.ai.api.embedding.AiEmbeddingService;
import tech.qiantong.qontology.ai.api.knowledge.AiSearchRequest;
import tech.qiantong.qontology.ai.api.knowledge.AiSearchResult;
import tech.qiantong.qontology.ai.api.knowledge.AiVectorDocument;
import tech.qiantong.qontology.ai.api.model.AiModelRef;
import tech.qiantong.qontology.ai.knowledge.vector.AiVectorStore;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Weaviate 向量存储适配器。
 *
 * @author qontology
 * @date 2026-10-14
 */
public final class WeaviateAiVectorStore implements AiVectorStore {
    private final WeaviateClient client;
    private final AiEmbeddingService embeddingService;
    private final String className;
    private final Map<AiModelRef, WeaviateVectorStore> stores = new ConcurrentHashMap<>();

    public WeaviateAiVectorStore(WeaviateClient client, AiEmbeddingService embeddingService, String className) {
        this.client = client;
        this.embeddingService = embeddingService;
        this.className = className;
    }

    @Override
    public void upsert(AiModelRef embeddingModel, Collection<AiVectorDocument> documents) {
        if (documents == null || documents.isEmpty()) {
            return;
        }
        store(embeddingModel).add(documents.stream()
                .map(document -> new Document(document.id(), document.content(), weaviateMetadata(document.metadata())))
                .toList());
    }

    @Override
    public List<AiSearchResult> search(AiSearchRequest request) {
        SearchRequest.Builder builder = SearchRequest.builder()
                .query(request.query())
                .topK(request.topK())
                .similarityThreshold(request.minScore());
        buildFilter(request.filters()).ifPresent(builder::filterExpression);
        return store(request.embeddingModel()).similaritySearch(builder.build()).stream()
                .map(document -> new AiSearchResult(document.getId(), document.getText(), resultMetadata(document.getMetadata()),
                        document.getScore() == null ? 0 : document.getScore()))
                .toList();
    }

    @Override
    public void delete(Collection<String> documentIds) {
        if (documentIds == null || documentIds.isEmpty() || !classExists()) {
            return;
        }
        // 直接按 id 批量删除：集合是共享的，不能依赖本进程已缓存的模型连接，否则重启后删除会静默失效。
        Result<BatchDeleteResponse> result = client.batch().objectsBatchDeleter()
                .withClassName(className)
                .withConsistencyLevel(WeaviateVectorStore.ConsistentLevel.QUORUM.name())
                .withWhere(deleteFilter(documentIds))
                .run();
        if (result.hasErrors()) {
            throw new IllegalStateException("删除 Weaviate 文档失败: " + result.getError());
        }
    }

    private WeaviateVectorStore store(AiModelRef modelRef) {
        return stores.computeIfAbsent(modelRef, ref -> {
            ensureClass();
            WeaviateVectorStoreOptions options = new WeaviateVectorStoreOptions();
            options.setObjectClass(className);
            return WeaviateVectorStore.builder(client, new DelegatingEmbeddingModel(embeddingService, ref))
                    .options(options)
                    .filterMetadataFields(List.of(
                            WeaviateVectorStore.MetadataField.number("project_id"),
                            WeaviateVectorStore.MetadataField.text("version_id"),
                            WeaviateVectorStore.MetadataField.text("element_type")))
                    .consistencyLevel(WeaviateVectorStore.ConsistentLevel.QUORUM)
                    .build();
        });
    }

    /**
     * Spring AI 1.1 的 WeaviateVectorStore 不再创建集合，写入前需要保证 {@code content} 和 {@code metadata}
     * 两个字段存在；向量由 qOntology 自己的嵌入模型提供，因此 vectorizer 固定为 none。
     */
    private void ensureClass() {
        if (classExists()) {
            return;
        }
        Result<Boolean> created = client.schema().classCreator().withClass(WeaviateClass.builder()
                .className(className)
                .description("qOntology AI 向量文档")
                .vectorizer("none")
                .properties(List.of(
                        Property.builder().name("content").dataType(List.of("text")).build(),
                        Property.builder().name("metadata").dataType(List.of("text")).build(),
                        Property.builder().name("meta_project_id").dataType(List.of("number")).build(),
                        Property.builder().name("meta_version_id").dataType(List.of("text")).build(),
                        Property.builder().name("meta_element_type").dataType(List.of("text")).build()))
                .build()).run();
        // 多实例同时初始化时另一方可能已建好，再次确认存在即可。
        if (created.hasErrors() && !classExists()) {
            throw new IllegalStateException("创建 Weaviate 集合失败: " + created.getError());
        }
    }

    /**
     * 检查 Weaviate 集合是否存在。
     *
     * @return 集合存在时返回 {@code true}，集合不存在时返回 {@code false}
     * @throws IllegalStateException 检查集合状态失败
     */
    private boolean classExists() {
        Result<Boolean> exists = client.schema().exists().withClassName(className).run();
        if (exists.hasErrors()) {
            if (exists.getError().getStatusCode() == 404) {
                return false;
            }
            throw new IllegalStateException("检查 Weaviate 集合失败: " + exists.getError());
        }
        return Boolean.TRUE.equals(exists.getResult());
    }

    /**
     * 移除 Spring AI 文档不接受的空元数据值。
     *
     * @param metadata 原始元数据
     * @return 不包含空值的元数据副本
     */
    static Map<String, Object> weaviateMetadata(Map<String, Object> metadata) {
        Map<String, Object> result = new LinkedHashMap<>(metadata);
        // Spring AI Document rejects null values; omitted optional keys are restored as null on search.
        result.values().removeIf(Objects::isNull);
        return result;
    }

    /**
     * 补回统一 schema 中允许为空的检索元数据。
     *
     * @param metadata Weaviate 检索元数据
     * @return 包含完整可选字段的元数据副本
     */
    static Map<String, Object> resultMetadata(Map<String, Object> metadata) {
        Map<String, Object> result = new LinkedHashMap<>(metadata);
        result.putIfAbsent("aliases", List.of());
        result.putIfAbsent("parent_path", null);
        result.putIfAbsent("domain", null);
        result.putIfAbsent("range", null);
        return result;
    }

    /**
     * 将向量文档 ID 集合转换为 Weaviate 批量删除过滤条件。
     *
     * @param documentIds 非空向量文档 ID 集合
     * @return 按文档 ID 精确匹配的过滤条件
     */
    static WhereFilter deleteFilter(Collection<String> documentIds) {
        WhereFilter filter = null;
        for (String documentId : documentIds) {
            WhereFilter equality = WhereFilter.builder()
                    .path("id")
                    .operator(Operator.Equal)
                    .valueText(documentId)
                    .build();
            filter = filter == null ? equality : WhereFilter.builder()
                    .operator(Operator.Or)
                    .operands(filter, equality)
                    .build();
        }
        return filter;
    }

    private static java.util.Optional<org.springframework.ai.vectorstore.filter.Filter.Expression> buildFilter(
            Map<String, Object> filters) {
        if (filters.isEmpty()) {
            return java.util.Optional.empty();
        }
        FilterExpressionBuilder builder = new FilterExpressionBuilder();
        FilterExpressionBuilder.Op combined = null;
        for (Map.Entry<String, Object> entry : filters.entrySet()) {
            FilterExpressionBuilder.Op equality = builder.eq(entry.getKey(), entry.getValue());
            combined = combined == null ? equality : builder.and(combined, equality);
        }
        return java.util.Optional.of(combined.build());
    }
}
