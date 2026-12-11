package com.ticketcompany.booking_service.messaging;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class RefundRequestPublisher {

    public static final String TOPIC = "refund-requests";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public RefundRequestPublisher(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void publish(RefundRequestedEvent event) {
        String key = event.bookingId().toString();
        String json = jsonMapper.writeValueAsString(event);
        kafkaTemplate.send(TOPIC, key, json).join();
    }
}