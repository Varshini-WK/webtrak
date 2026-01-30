package com.webtrak.employee_service.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerUtil {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendMessage(String topic, String key, String message) {
        try {
            kafkaTemplate.send(topic, key, message);
            log.info("Message sent to topic {} with key {}: {}", topic, key, message);
        } catch (Exception e) {
            log.error("Error sending message to Kafka topic {}: {}", topic, e.getMessage());
        }
    }
}

