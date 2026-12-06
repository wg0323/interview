package com.javainterview.content.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.content.entity.SensitiveWord;
import com.javainterview.content.mapper.SensitiveWordMapper;
import com.javainterview.content.service.SensitiveWordService;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 敏感词实现：内存快照 60 秒刷新，避免每次校验都查库。
 */
@Service
public class SensitiveWordServiceImpl extends ServiceImpl<SensitiveWordMapper, SensitiveWord>
        implements SensitiveWordService {

    private static final Integer STATUS_ENABLED = 1;
    private static final Duration CACHE_TTL = Duration.ofSeconds(60);

    private volatile Set<String> cachedWords = Set.of();
    private volatile long loadedAt;

    @Override
    public boolean contains(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (String word : words()) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<SensitiveWord> listEnabled() {
        return lambdaQuery().eq(SensitiveWord::getStatus, STATUS_ENABLED).list();
    }

    @Override
    public void refresh() {
        synchronized (this) {
            cachedWords = Set.of();
            loadedAt = 0;
        }
    }

    @Override
    public void deletePhysical(Long id) {
        baseMapper.physicalDeleteById(id);
        refresh();
    }

    private Set<String> words() {
        long now = System.currentTimeMillis();
        if (now - loadedAt < CACHE_TTL.toMillis()) {
            return cachedWords;
        }
        synchronized (this) {
            if (System.currentTimeMillis() - loadedAt < CACHE_TTL.toMillis()) {
                return cachedWords;
            }
            cachedWords = listEnabled().stream()
                    .map(SensitiveWord::getWord)
                    .filter(word -> word != null && !word.isEmpty())
                    .collect(Collectors.toUnmodifiableSet());
            loadedAt = System.currentTimeMillis();
            return cachedWords;
        }
    }
}
