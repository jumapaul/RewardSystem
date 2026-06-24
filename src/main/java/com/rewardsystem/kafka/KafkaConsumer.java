package com.rewardsystem.kafka;

import com.rewardsystem.dto.RewardEvent;
import com.rewardsystem.entity.Points;
import com.rewardsystem.repository.PointsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
public class KafkaConsumer {
    private static final String TOPIC = "Rewards";
    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);
    private final PointsRepository pointsRepository;

    public KafkaConsumer(PointsRepository pointsRepository) {
        this.pointsRepository = pointsRepository;
    }


    @RetryableTopic(attempts = "4",
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 15000),
            exclude = {NullPointerException.class, RuntimeException.class})
    @KafkaListener(topics = TOPIC, groupId = "rewards")
    public void listen(RewardEvent event) {

        try {
            log.info("-------------->Receiving {} points: ", event.getTotalPoints());
            Points points = pointsRepository.findByUserId(event.getUserId()).orElse(null);

            if (points==null) {
                points = new Points(
                        event.getUserId(),
                        event.getTotalPoints(),
                        event.getCreatedAt()
                );
            } else {
                points.setTotalPoints(points.getTotalPoints() + event.getTotalPoints());
            }

            pointsRepository.save(points);
        } catch (RuntimeException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @DltHandler
    public void addToDlt(RewardEvent event) {
        log.info("----------->Adding: {}, for topic: {} to DLT", event.getTotalPoints(), TOPIC);
    }
}
