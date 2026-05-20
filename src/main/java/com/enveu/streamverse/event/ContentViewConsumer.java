package com.enveu.streamverse.event;

import com.enveu.streamverse.entity.ContentEntity;
import com.enveu.streamverse.repository.ContentRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ContentViewConsumer {

    private final ContentRepository contentRepository;

    public ContentViewConsumer(ContentRepository contentRepository) {
        this.contentRepository = contentRepository;
    }

    @KafkaListener(topics = "content.viewed", groupId = "streamverse-content-group")
    @Transactional
    public void onContentViewed(ConsumerRecord<String, String> record) {
        String contentId = record.value();
        contentRepository.findById(contentId).ifPresent(content -> {
            content.setViewCount(content.getViewCount() + 1);
            contentRepository.save(content);
        });
    }
}
