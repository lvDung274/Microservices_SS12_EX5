package com.example.notificationservice.listeners;

import com.example.notificationservice.events.ShippingStatus;
import com.example.notificationservice.events.ShippingStatusEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ShippingStatusListener {

    @KafkaListener(topics = "${app.topic.shipping-status}")
    public void onShippingStatus(ShippingStatusEvent event) {
        if (event.status() != ShippingStatus.DELIVERED) {
            return;
        }
        // Giả lập gửi SMS: thay bằng nhà cung cấp SMS thật khi triển khai
        log.info("[SMS] Chúc mừng! Đơn hàng #{} của quý khách đã được giao thành công.", event.orderId());
    }
}
