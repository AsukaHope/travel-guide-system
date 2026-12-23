package com.travelguide.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * 简单的 Redis 读写封装：Redis 不可用时自动降级，不影响主流程。
 * 用于热点攻略缓存（见 RecommendService）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    private final StringRedisTemplate redisTemplate;

    /** 连续失败后暂时跳过 Redis，避免每次请求都等待超时 */
    private volatile long disabledUntil = 0L;

    private boolean available() {
        return System.currentTimeMillis() >= disabledUntil;
    }

    private void markFailure(Exception e) {
        disabledUntil = System.currentTimeMillis() + 60_000L;
        log.warn("Redis 不可用，已临时降级为直接查询数据库：{}", e.getMessage());
    }

    public String get(String key) {
        if (!available()) {
            return null;
        }
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            markFailure(e);
            return null;
        }
    }

    public void set(String key, String value, Duration ttl) {
        if (!available()) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
        } catch (Exception e) {
            markFailure(e);
        }
    }

    public void delete(String key) {
        if (!available()) {
            return;
        }
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            markFailure(e);
        }
    }
}
