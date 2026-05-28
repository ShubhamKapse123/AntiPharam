package com.pharma.order.adapter.outbound.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void publishEvent(String topic, String key, String payload) {
        log.debug("Publishing event to topic {}: {}", topic, payload);
        kafkaTemplate.send(topic, key, payload);
    }
}
