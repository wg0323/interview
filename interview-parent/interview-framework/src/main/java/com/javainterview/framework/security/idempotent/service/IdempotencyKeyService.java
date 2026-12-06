package com.javainterview.framework.security.idempotent.service;

import com.javainterview.framework.security.idempotent.IdempotencyResult;

/**
 * 幂等键的 Redisson 状态读写。
 */
public interface IdempotencyKeyService {

    IdempotencyResult acquire(String scope, String userId, String key, String fingerprint);

    void complete(String scope, String userId, String key,
                  String fingerprint, String executionId, String resultJson);

    void release(String scope, String userId, String key, String fingerprint, String executionId);
}
