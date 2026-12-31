package com.example.promotionservice.models.services;

import com.example.promotionservice.configs.RedisConfig;
import com.example.promotionservice.models.entities.Promotion;
import com.example.promotionservice.models.repositories.PromotionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService {
    private final PromotionRepository promotionRepository;
    private final StringRedisTemplate stringRedisTemplate;

    // Lưu DB xong (đã commit) rồi mới phát thông báo
    public Promotion apply(Long productId, Double salePrice) {
        Promotion promotion = promotionRepository.save(new Promotion(productId, salePrice));
        publish(productId);
        return promotion;
    }

    public void remove(Long productId) {
        promotionRepository.deleteById(productId);
        publish(productId);
    }

    private void publish(Long productId) {
        stringRedisTemplate.convertAndSend(RedisConfig.CHANNEL_PROMOTION, String.valueOf(productId));
        log.info("Đã gửi productId={} vào channel {}", productId, RedisConfig.CHANNEL_PROMOTION);
    }
}
