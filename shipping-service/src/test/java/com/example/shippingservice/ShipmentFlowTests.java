package com.example.shippingservice;

import com.example.shippingservice.controllers.ShipmentController;
import com.example.shippingservice.events.ShippingStatus;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@EmbeddedKafka(partitions = 3, topics = "shipping-status")
class ShipmentFlowTests {
    @Autowired
    ShipmentController controller;
    @Autowired
    EmbeddedKafkaBroker broker;

    @Test
    void publishesEventKeyedByOrderId() {
        controller.updateStatus(7L, new ShipmentController.StatusReq(ShippingStatus.DELIVERED));

        try (Consumer<String, String> consumer = new DefaultKafkaConsumerFactory<>(
                KafkaTestUtils.consumerProps(broker, "test", true),
                new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            broker.consumeFromAnEmbeddedTopic(consumer, "shipping-status");
            var record = KafkaTestUtils.getSingleRecord(consumer, "shipping-status");

            assertThat(record.key()).isEqualTo("7");
            assertThat(record.value()).contains("\"orderId\":7", "\"status\":\"DELIVERED\"");
        }
    }
}
