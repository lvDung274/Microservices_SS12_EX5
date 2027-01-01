package com.example.orderservice.events;

import java.time.Instant;

public record ShippingStatusEvent(Long orderId, ShippingStatus status, Instant occurredAt) {
}
