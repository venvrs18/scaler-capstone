package project.scaler.capstone.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import project.scaler.capstone.event.KafkaEvents.UserRegisteredEvent;

@Component
public class UserRegisteredConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserRegisteredConsumer.class);

    @KafkaListener(
            topics = "${app.kafka.topics.user-registered:user.registered}",
            groupId = "${spring.kafka.consumer.group-id:user-service-group}"
    )
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("Consumed UserRegisteredEvent: userId={}, email={}, name={} {}, registeredAt={}",
                event.userId(),
                event.email(),
                event.firstName(),
                event.lastName(),
                event.registeredAt());
    }
}