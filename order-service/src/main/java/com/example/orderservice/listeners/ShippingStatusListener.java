package com.example.orderservice.listeners;

import com.example.orderservice.entities.OrderStatus;
import com.example.orderservice.events.ShippingStatus;
import com.example.orderservice.events.ShippingStatusEvent;
import com.example.orderservice.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShippingStatusListener {
    private final OrderRepository orderRepository;

    // Nhận trùng sự kiện cũng không sao: đặt COMPLETED nhiều lần cho cùng kết quả
    @KafkaListener(topics = "${app.topic.shipping-status}")
    public void onShippingStatus(ShippingStatusEvent event) {
        if (event.status() != ShippingStatus.DELIVERED) {
            return;
        }
        if (event.orderId() == null) {
            log.warn("Sự kiện thiếu orderId, bỏ qua: {}", event);
            return;
        }
        orderRepository.findById(event.orderId()).ifPresentOrElse(order -> {
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);
            log.info("Đơn hàng {} -> COMPLETED", order.getId());
        }, () -> log.warn("Không tìm thấy đơn hàng {}, bỏ qua", event.orderId()));
    }
}
