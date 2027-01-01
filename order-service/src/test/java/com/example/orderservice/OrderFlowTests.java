package com.example.orderservice;

import com.example.orderservice.entities.Order;
import com.example.orderservice.entities.OrderStatus;
import com.example.orderservice.repositories.OrderRepository;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.datasource.url=jdbc:h2:mem:orders",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@EmbeddedKafka(partitions = 1, topics = "shipping-status")
class OrderFlowTests {
    @Autowired
    OrderRepository orderRepository;
    @Autowired
    EmbeddedKafkaBroker broker;

    @Test
    void onlyDeliveredCompletesTheOrder() {
        Long inTransit = orderRepository.save(new Order("A")).getId();
        Long delivered = orderRepository.save(new Order("B")).getId();
        var producers = new DefaultKafkaProducerFactory<>(KafkaTestUtils.producerProps(broker),
                new StringSerializer(), new StringSerializer());
        var template = new KafkaTemplate<>(producers);

        // Message hỏng không được làm kẹt các message phía sau
        template.send("shipping-status", "x", "not-json");
        template.send("shipping-status", "1", event(inTransit, "IN_TRANSIT"));
        template.send("shipping-status", "2", event(delivered, "DELIVERED"));

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(status(delivered)).isEqualTo(OrderStatus.COMPLETED));
        assertThat(status(inTransit)).isEqualTo(OrderStatus.CREATED);
        producers.destroy();
    }

    private OrderStatus status(Long id) {
        return orderRepository.findById(id).orElseThrow().getStatus();
    }

    private static String event(Long orderId, String status) {
        return "{\"orderId\":%d,\"status\":\"%s\",\"occurredAt\":\"2027-01-02T00:00:00Z\"}".formatted(orderId, status);
    }
}
