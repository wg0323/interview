package com.javainterview.search.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.javainterview.common.exception.ServiceUnavailableException;
import com.javainterview.search.constant.SearchIndexConstant;
import com.javainterview.search.dto.SearchBulkItem;
import com.javainterview.search.dto.SearchHit;
import com.javainterview.search.dto.SearchPage;
import com.javainterview.search.service.SearchIndexer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.entity.ContentType;
import org.apache.http.nio.entity.NStringEntity;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.client.RestClient;
import org.springframework.stereotype.Component;

/**
 * Elasticsearch 7.12.1 低层客户端实现：索引初始化、批量写入与查询。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ElasticsearchIndexer implements SearchIndexer {

    private static final ContentType NDJSON =
            ContentType.create("application/x-ndjson", StandardCharsets.UTF_8);

    private static final String QUESTION_MAPPING = """
            {
              "settings": {"number_of_shards": 1, "number_of_replicas": 0},
              "mappings": {
                "properties": {
                  "id": {"type": "keyword"},
                  "categoryId": {"type": "keyword"},
                  "title": {
                    "type": "text",
                    "analyzer": "ik_smart",
                    "fields": {"standard": {"type": "text", "analyzer": "standard"}}
                  },
                  "answerText": {"type": "text", "analyzer": "ik_smart"},
                  "tags": {"type": "keyword"},
                  "difficulty": {"type": "integer"},
                  "type": {"type": "integer"},
                  "status": {"type": "integer"}
                }
              }
            }
            """;

    private static final String EXPERIENCE_MAPPING = """
            {
              "settings": {"number_of_shards": 1, "number_of_replicas": 0},
              "mappings": {
                "properties": {
                  "id": {"type": "keyword"},
                  "title": {"type": "text", "analyzer": "ik_smart"},
                  "content": {"type": "text", "analyzer": "ik_smart"},
                  "company": {"type": "keyword"},
                  "role": {"type": "keyword"},
                  "interviewDate": {"type": "keyword"},
                  "round": {"type": "keyword"},
                  "result": {"type": "keyword"},
                  "tags": {"type": "keyword"},
                  "likeCount": {"type": "integer"},
                  "commentCount": {"type": "integer"},
                  "status": {"type": "integer"}
                }
              }
            }
            """;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    private volatile boolean ready;

    @Override
    public void ensureIndices() {
        if (ready) {
            return;
        }
        synchronized (this) {
            if (ready) {
                return;
            }
            try {
                createIndexIfAbsent(SearchIndexConstant.QUESTION_INDEX, QUESTION_MAPPING);
                createIndexIfAbsent(SearchIndexConstant.EXPERIENCE_INDEX, EXPERIENCE_MAPPING);
                ensureAlias(SearchIndexConstant.QUESTION_INDEX, SearchIndexConstant.QUESTION_ALIAS);
                ensureAlias(SearchIndexConstant.EXPERIENCE_INDEX, SearchIndexConstant.EXPERIENCE_ALIAS);
                ready = true;
            } catch (IOException exception) {
                log.warn("搜索索引初始化失败: {}", exception.getMessage());
                throw new ServiceUnavailableException("搜索索引初始化失败", exception);
            }
        }
    }

    @Override
    public void bulk(String index, List<SearchBulkItem> items) {
        if (items.isEmpty()) {
            return;
        }
        try {
            StringBuilder body = new StringBuilder();
            for (SearchBulkItem item : items) {
                if (item.delete()) {
                    body.append("{\"delete\":{\"_index\":\"")
                            .append(index)
                            .append("\",\"_id\":\"")
                            .append(item.id())
                            .append("\"}}\n");
                    continue;
                }
                body.append("{\"index\":{\"_index\":\"")
                        .append(index)
                        .append("\",\"_id\":\"")
                        .append(item.id())
                        .append("\"}}\n");
                body.append(objectMapper.writeValueAsString(item.document())).append('\n');
            }
            Request request = new Request("POST", "/_bulk");
            request.setEntity(new NStringEntity(body.toString(), NDJSON));
            Response response = restClient.performRequest(request);
            JsonNode root = objectMapper.readTree(response.getEntity().getContent());
            if (root.path("errors").asBoolean()) {
                throw new ServiceUnavailableException("ES 批量索引存在失败项");
            }
        } catch (IOException exception) {
            throw new ServiceUnavailableException("ES 批量索引失败", exception);
        }
    }

    @Override
    public SearchPage search(String alias, String queryJson) {
        try {
            Request request = new Request("POST", "/" + alias + "/_search");
            request.setJsonEntity(queryJson);
            Response response = restClient.performRequest(request);
            JsonNode root = objectMapper.readTree(response.getEntity().getContent());
            JsonNode hitsNode = root.path("hits");
            long total = hitsNode.path("total").path("value").asLong(0);
            List<SearchHit> hits = new ArrayList<>();
            for (JsonNode hitNode : hitsNode.path("hits")) {
                String id = hitNode.path("_id").asText();
                Map<String, Object> source = objectMapper.convertValue(
                        hitNode.path("_source"), new TypeReference<Map<String, Object>>() {
                        });
                Map<String, List<String>> highlight = new LinkedHashMap<>();
                JsonNode highlightNode = hitNode.path("highlight");
                highlightNode.fieldNames().forEachRemaining(field -> {
                    List<String> fragments = new ArrayList<>();
                    highlightNode.path(field).forEach(node -> fragments.add(node.asText()));
                    highlight.put(field, fragments);
                });
                hits.add(new SearchHit(id, source, highlight));
            }
            return new SearchPage(total, hits);
        } catch (IOException exception) {
            throw new ServiceUnavailableException("搜索服务暂不可用", exception);
        }
    }

    private void createIndexIfAbsent(String index, String mapping) throws IOException {
        Request head = new Request("HEAD", "/" + index);
        try {
            Response response = restClient.performRequest(head);
            if (response.getStatusLine().getStatusCode() == 200) {
                return;
            }
        } catch (ResponseException exception) {
            if (exception.getResponse().getStatusLine().getStatusCode() != 404) {
                throw exception;
            }
        }
        Request create = new Request("PUT", "/" + index);
        create.setJsonEntity(mapping);
        restClient.performRequest(create);
        log.info("创建 ES 索引 {}", index);
    }

    /**
     * 保证别名只指向目标索引；从旧索引（如 experience_v1）原子迁移，不删除旧索引。
     */
    private void ensureAlias(String index, String alias) throws IOException {
        Set<String> current = currentAliasIndices(alias);
        if (current.size() == 1 && current.contains(index)) {
            return;
        }
        ObjectNode body = objectMapper.createObjectNode();
        ArrayNode actions = body.putArray("actions");
        for (String oldIndex : current) {
            ObjectNode remove = actions.addObject().putObject("remove");
            remove.put("index", oldIndex);
            remove.put("alias", alias);
        }
        ObjectNode add = actions.addObject().putObject("add");
        add.put("index", index);
        add.put("alias", alias);
        Request request = new Request("POST", "/_aliases");
        request.setJsonEntity(body.toString());
        restClient.performRequest(request);
        log.info("切换 ES 别名 {} -> {}，原指向 {}", alias, index, current);
    }

    private Set<String> currentAliasIndices(String alias) throws IOException {
        Request request = new Request("GET", "/_alias/" + alias);
        try {
            Response response = restClient.performRequest(request);
            JsonNode root = objectMapper.readTree(response.getEntity().getContent());
            Set<String> indices = new LinkedHashSet<>();
            root.fieldNames().forEachRemaining(indices::add);
            return indices;
        } catch (ResponseException exception) {
            if (exception.getResponse().getStatusLine().getStatusCode() != 404) {
                throw exception;
            }
            return Set.of();
        }
    }
}
