package com.example.shippingservice.controllers;

import com.example.shippingservice.events.ShippingStatus;
import com.example.shippingservice.events.ShippingStatusEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@RestController
@RequestMapping("/api/v1/shipments")
public class ShipmentController {
    private final KafkaTemplate<String, ShippingStatusEvent> kafkaTemplate;
    private final String topic;

    public ShipmentController(KafkaTemplate<String, ShippingStatusEvent> kafkaTemplate,
                              @Value("${app.topic.shipping-status}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public record StatusReq(ShippingStatus status) {
    }

    // Shipper bấm "Đã giao hàng" -> { "status": "DELIVERED" }
    @PostMapping("/{orderId}/status")
    public ShippingStatusEvent updateStatus(@PathVariable Long orderId, @RequestBody StatusReq req) {
        if (req.status() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thiếu status");
        }
        ShippingStatusEvent event = new ShippingStatusEvent(orderId, req.status(), Instant.now());
        try {
            // Key = orderId để các sự kiện của cùng một đơn vào cùng partition, giữ đúng thứ tự
            kafkaTemplate.send(topic, String.valueOf(orderId), event).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(e);
        } catch (ExecutionException | TimeoutException | RuntimeException e) {
            throw unavailable(e);
        }
        log.info("Đã gửi {} vào topic {}", event, topic);
        return event;
    }

    private ResponseStatusException unavailable(Exception cause) {
        log.error("Không gửi được sự kiện vào Kafka", cause);
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa gửi được, vui lòng thử lại", cause);
    }
}
