package project.scaler.capstone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import project.scaler.capstone.event.KafkaEvents.UserRegisteredEvent;

import java.time.LocalDateTime;

@Service
public class UserEventProducer {

    private static final Logger log = LoggerFactory.getLogger(UserEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String userRegisteredTopic;

    public UserEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topics.user-registered:user.registered}") String userRegisteredTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.userRegisteredTopic = userRegisteredTopic;
    }

    public void publishUserRegistered(Long userId, String email, String firstName, String lastName) {
        UserRegisteredEvent event = new UserRegisteredEvent(
                userId,
                email,
                firstName,
                lastName,
                LocalDateTime.now()
        );
        kafkaTemplate.send(userRegisteredTopic, String.valueOf(userId), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish UserRegisteredEvent for userId={}", userId, ex);
                    } else {
                        log.info("Published UserRegisteredEvent to topic={} partition={} offset={} for userId={}",
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset(),
                                userId);
                    }
                });
    }
}