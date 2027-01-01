package com.example.orderservice.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaErrorConfig {
    // Lỗi tạm thời (vd: DB đang tắt) -> thử lại mỗi 2 giây đến khi được, không bỏ mất sự kiện.
    // Lỗi đọc JSON không được thử lại, chỉ ghi log rồi bỏ qua.
    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(2000L, FixedBackOff.UNLIMITED_ATTEMPTS));
    }
}
