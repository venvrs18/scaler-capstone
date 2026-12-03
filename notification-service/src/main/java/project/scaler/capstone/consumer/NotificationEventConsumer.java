package project.scaler.capstone.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import project.scaler.capstone.event.KafkaEvents.OrderPlacedEvent;
import project.scaler.capstone.event.KafkaEvents.PaymentCompletedEvent;
import project.scaler.capstone.event.KafkaEvents.UserRegisteredEvent;
import project.scaler.capstone.service.NotificationSenderService;

@Component
public class NotificationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final NotificationSenderService notificationSenderService;

    public NotificationEventConsumer(NotificationSenderService notificationSenderService) {
        this.notificationSenderService = notificationSenderService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.user-registered:user.registered}",
            groupId = "${spring.kafka.consumer.group-id:notification-service-group}",
            containerFactory = "userRegisteredListenerContainerFactory"
    )
    public void onUserRegistered(UserRegisteredEvent event) {
        log.info("Consumed UserRegisteredEvent for userId={} email={}", event.userId(), event.email());
        notificationSenderService.sendWelcomeNotification(event);
    }

    @KafkaListener(
            topics = "${app.kafka.topics.order-placed:order.placed}",
            groupId = "${spring.kafka.consumer.group-id:notification-service-group}",
            containerFactory = "orderPlacedListenerContainerFactory"
    )
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("Consumed OrderPlacedEvent for orderReference={}", event.orderReference());
        notificationSenderService.sendOrderPlacedNotification(event);
    }

    @KafkaListener(
            topics = "${app.kafka.topics.payment-completed:payment.completed}",
            groupId = "${spring.kafka.consumer.group-id:notification-service-group}",
            containerFactory = "paymentCompletedListenerContainerFactory"
    )
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        log.info("Consumed PaymentCompletedEvent for orderReference={}", event.orderReference());
        notificationSenderService.sendPaymentCompletedNotification(event);
    }
}