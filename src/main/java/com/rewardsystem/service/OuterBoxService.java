package com.rewardsystem.service;

import com.rewardsystem.dto.RewardEvent;
import com.rewardsystem.entity.RewardOuterBoxEntity;
import com.rewardsystem.kafka.KafkaProducer;
import com.rewardsystem.repository.OuterBoxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class OuterBoxService {
    private static final Logger log = LoggerFactory.getLogger(OuterBoxService.class);
    private final OuterBoxRepository outerboxRepository;
    private final KafkaProducer kafkaProducer;

    public OuterBoxService(OuterBoxRepository repository, KafkaProducer kafkaProducer) {
        this.outerboxRepository = repository;
        this.kafkaProducer = kafkaProducer;
    }

    @Scheduled(fixedRate = 60_000)
    public void pullAndPublishToKafka() {
        List<RewardOuterBoxEntity> events = outerboxRepository.findAll();
        events.forEach(event -> publishEvent(event).whenComplete((result, ex) -> {
            log.info("------------>Record Offset: {}", result.getRecordMetadata());
            log.info("------------>Producer Offset: {}", result.getProducerRecord());
            if (ex == null) {
                log.info("-------->Sent message with offset: {}", result.getRecordMetadata().offset());
                outerboxRepository.delete(event);
            } else {
                log.info("-------->Unable to send message with offset: {} due to: {}",
                        result.getRecordMetadata().offset(), ex.getMessage());
            }
        }));
    }

    private CompletableFuture<SendResult<String, RewardEvent>> publishEvent(RewardOuterBoxEntity entity) {
        RewardEvent event = new RewardEvent(
                entity.getId(),
                entity.getUserId(),
                entity.getTotalPoints(),
                entity.getCreatedAt()
        );

        return kafkaProducer.publish(event);
    }
}
