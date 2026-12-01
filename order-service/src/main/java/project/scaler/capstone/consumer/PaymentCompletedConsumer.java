package project.scaler.capstone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import project.scaler.capstone.event.KafkaEvents.PaymentCompletedEvent;

@Component
public class PaymentCompletedConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentCompletedConsumer.class);
    private final OrderService orderService;

    public PaymentCompletedConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.payment-completed:payment.completed}",
            groupId = "${spring.kafka.consumer.group-id:order-service-group}"
    )
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        log.info("Consumed PaymentCompletedEvent orderRef={} status={}", event.orderReference(), event.status());
        orderService.updateOrderStatusFromPayment(event);
    }
}