package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;

@SpringBootTest
@EmbeddedKafka(partitions = 3, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderFlowTest {

    @Autowired
    OrderEvents events;

    @Autowired
    EmbeddedKafkaBroker broker;

    @Test
    void orderIsPublishedAsJsonKeyedByCustomer() {
        events.publish(new OrderPlaced("ORD-1", "test-asha", 125_000)).join();

        ConsumerRecord<String, String> record = firstWithKey(KafkaTopics.ORDERS, "test-asha");
        assertThat(record.value()).contains("\"orderId\":\"ORD-1\"", "\"amountPaise\":125000");
    }

    @Test
    void sameKeyAlwaysGoesToSamePartition() {
        int first = events.publish(new OrderPlaced("ORD-2", "test-meera", 100)).join().getRecordMetadata().partition();
        int second = events.publish(new OrderPlaced("ORD-3", "test-meera", 200)).join().getRecordMetadata().partition();
        assertThat(second).isEqualTo(first);
    }

    @Test
    void invalidOrderEndsInDeadLetterTopic() {
        events.publish(new OrderPlaced("ORD-4", "test-ravi", 0)).join();

        ConsumerRecord<String, String> dead = firstWithKey(KafkaTopics.ORDERS_DLT, "test-ravi");
        assertThat(header(dead, KafkaHeaders.DLT_EXCEPTION_CAUSE_FQCN)).isEqualTo("java.lang.IllegalArgumentException");
        assertThat(header(dead, KafkaHeaders.DLT_ORIGINAL_TOPIC)).isEqualTo(KafkaTopics.ORDERS);
    }

    private ConsumerRecord<String, String> firstWithKey(String topic, String key) {
        Map<String, Object> props = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (var consumer = new KafkaConsumer<>(props, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of(topic));
            long deadline = System.currentTimeMillis() + 30_000;
            while (System.currentTimeMillis() < deadline) {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(500))) {
                    if (key.equals(record.key())) {
                        return record;
                    }
                }
            }
        }
        throw new AssertionError("no record with key " + key + " on " + topic);
    }

    private static String header(ConsumerRecord<?, ?> record, String name) {
        return new String(record.headers().lastHeader(name).value(), StandardCharsets.UTF_8);
    }
}
