package com.example.productservice.service;

import com.example.productservice.configs.RedisConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class PromotionReceiver {
    private final Cache productCache;

    public PromotionReceiver(CacheManager cacheManager) {
        this.productCache = Objects.requireNonNull(cacheManager.getCache(RedisConfig.CACHE_PRODUCTS));
    }

    public void receiveMessage(String message) {
        Long productId = Long.valueOf(message);
        productCache.evict(productId);
        // Xóa thêm lần nữa: request đang đọc DB dở có thể vừa ghi lại giá cũ vào cache
        CompletableFuture.delayedExecutor(500, TimeUnit.MILLISECONDS)
                .execute(() -> productCache.evict(productId));
        log.info("Khuyến mãi thay đổi -> đã xóa cache sản phẩm {}", productId);
    }
}
