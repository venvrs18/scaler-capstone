package project.scaler.capstone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import project.scaler.capstone.event.KafkaEvents.CartCheckoutEvent;

@Component
public class CartCheckoutConsumer {

    private static final Logger log = LoggerFactory.getLogger(CartCheckoutConsumer.class);
    private final OrderService orderService;

    public CartCheckoutConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.cart-checkout:cart.checkout}",
            groupId = "${spring.kafka.consumer.group-id:order-service-group}"
    )
    public void onCartCheckout(CartCheckoutEvent event) {
        log.info("Consumed CartCheckoutEvent orderRef={} userId={}", event.orderReference(), event.userId());
        orderService.createOrderFromCheckout(event);
    }
}