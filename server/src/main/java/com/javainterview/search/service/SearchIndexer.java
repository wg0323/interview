package com.javainterview.search.service;

import com.javainterview.search.dto.SearchBulkItem;
import com.javainterview.search.dto.SearchPage;
import java.util.List;

/**
 * 搜索索引执行器，屏蔽低层 RestClient 细节，便于单元测试替身。
 */
public interface SearchIndexer {

    void ensureIndices();

    void bulk(String index, List<SearchBulkItem> items);

    SearchPage search(String alias, String queryJson);
}
