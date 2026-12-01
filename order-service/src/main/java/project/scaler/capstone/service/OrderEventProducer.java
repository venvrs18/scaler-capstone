package project.scaler.capstone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import project.scaler.capstone.event.KafkaEvents.OrderPlacedEvent;

@Service
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String orderPlacedTopic;

    public OrderEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topics.order-placed:order.placed}") String orderPlacedTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.orderPlacedTopic = orderPlacedTopic;
    }

    public void publishOrderPlaced(OrderPlacedEvent event) {
        kafkaTemplate.send(orderPlacedTopic, event.orderReference(), event)
                .whenComplete((res, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish OrderPlacedEvent orderRef={}", event.orderReference(), ex);
                    } else {
                        log.info("Published OrderPlacedEvent orderRef={} status={}", event.orderReference(), event.status());
                    }
                });
    }
}