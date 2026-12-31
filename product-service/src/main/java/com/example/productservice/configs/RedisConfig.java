package com.example.productservice.configs;

import com.example.productservice.models.dto.res.ProductRes;
import com.example.productservice.service.PromotionReceiver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import java.time.Duration;

@Configuration
public class RedisConfig {
    public static final String CACHE_PRODUCTS = "products";
    public static final String CHANNEL_PROMOTION = "promotion-updates";

    // Cache "products": TTL lấy từ application.yaml, value lưu dạng JSON để dễ đọc bằng redis-cli
    @Bean
    public RedisCacheManagerBuilderCustomizer productCacheCustomizer(
            @Value("${spring.cache.redis.time-to-live}") Duration timeToLive) {
        return builder -> builder.withCacheConfiguration(
                CACHE_PRODUCTS,
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(timeToLive)
                        .serializeValuesWith(SerializationPair.fromSerializer(
                                new JacksonJsonRedisSerializer<>(ProductRes.class)))
        );
    }

    @Bean
    public MessageListenerAdapter listenerAdapter(PromotionReceiver receiver) {
        return new MessageListenerAdapter(receiver, "receiveMessage");
    }

    // Đăng ký lắng nghe channel promotion-updates
    @Bean
    public RedisMessageListenerContainer container(
            RedisConnectionFactory connectionFactory,
            MessageListenerAdapter listenerAdapter) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(listenerAdapter, new ChannelTopic(CHANNEL_PROMOTION));
        return container;
    }
}
