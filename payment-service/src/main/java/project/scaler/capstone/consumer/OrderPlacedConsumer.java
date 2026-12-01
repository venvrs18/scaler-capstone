package project.scaler.capstone.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import project.scaler.capstone.event.KafkaEvents.OrderPlacedEvent;
import project.scaler.capstone.service.PaymentService;

@Component
public class OrderPlacedConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderPlacedConsumer.class);

    private final PaymentService paymentService;

    public OrderPlacedConsumer(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.order-placed:order.placed}",
            groupId = "${spring.kafka.consumer.group-id:payment-service-group}"
    )
    public void handleOrderPlaced(OrderPlacedEvent event) {
        log.info("Consumed OrderPlacedEvent: orderReference={}, userId={}, totalAmount={}, status={}",
                event.orderReference(),
                event.userId(),
                event.totalAmount(),
                event.status());

        paymentService.processOrderPayment(event);
    }
}