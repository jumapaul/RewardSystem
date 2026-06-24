package com.rewardsystem.kafka;

import com.rewardsystem.dto.RewardEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class KafkaProducer {
    private static final String TOPIC = "Rewards";
    private static final Logger log = LoggerFactory.getLogger(KafkaProducer.class);
    private final KafkaTemplate<String, RewardEvent> kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String, RewardEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, RewardEvent>> publish(RewardEvent event) {

        log.info("------------->Event is: {}", event);
        log.info("------------->Event total points is: {}", event.getTotalPoints());
        Integer key = event.getId();
        return kafkaTemplate.send(TOPIC, key.toString(), event);
    }
}
