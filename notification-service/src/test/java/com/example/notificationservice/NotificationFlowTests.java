package com.example.notificationservice;

import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@EmbeddedKafka(partitions = 1, topics = "shipping-status")
@ExtendWith(OutputCaptureExtension.class)
class NotificationFlowTests {
    @Autowired
    EmbeddedKafkaBroker broker;

    @Test
    void sendsSmsOnlyWhenDelivered(CapturedOutput output) {
        var producers = new DefaultKafkaProducerFactory<>(KafkaTestUtils.producerProps(broker),
                new StringSerializer(), new StringSerializer());
        var template = new KafkaTemplate<>(producers);

        template.send("shipping-status", "1", "{\"orderId\":101,\"status\":\"IN_TRANSIT\"}");
        template.send("shipping-status", "2", "{\"orderId\":202,\"status\":\"DELIVERED\"}");

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(output).contains("Đơn hàng #202"));
        assertThat(output).doesNotContain("Đơn hàng #101");
        producers.destroy();
    }
}
