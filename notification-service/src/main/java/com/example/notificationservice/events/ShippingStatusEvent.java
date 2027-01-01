package com.example.notificationservice.events;

import java.time.Instant;

public record ShippingStatusEvent(Long orderId, ShippingStatus status, Instant occurredAt) {
}
