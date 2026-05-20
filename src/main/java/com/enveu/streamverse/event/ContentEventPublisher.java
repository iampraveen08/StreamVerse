package com.enveu.streamverse.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ContentEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public ContentEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishViewEvent(String contentId) {
        kafkaTemplate.send("content.viewed", contentId, contentId);
    }
}
