package project.scaler.capstone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import project.scaler.capstone.event.KafkaEvents.CartCheckoutEvent;

@Service
public class CartEventProducer {

    private static final Logger log = LoggerFactory.getLogger(CartEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String cartCheckoutTopic;

    public CartEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topics.cart-checkout:cart.checkout}") String cartCheckoutTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.cartCheckoutTopic = cartCheckoutTopic;
    }

    public void publishCartCheckout(CartCheckoutEvent event) {
        kafkaTemplate.send(cartCheckoutTopic, String.valueOf(event.userId()), event)
                .whenComplete((res, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish CartCheckoutEvent for orderRef={}", event.orderReference(), ex);
                    } else {
                        log.info("Published CartCheckoutEvent orderRef={} to partition={} offset={}",
                                event.orderReference(),
                                res.getRecordMetadata().partition(),
                                res.getRecordMetadata().offset());
                    }
                });
    }
}