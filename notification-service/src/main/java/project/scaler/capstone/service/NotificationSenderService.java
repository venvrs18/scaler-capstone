package project.scaler.capstone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import project.scaler.capstone.event.KafkaEvents.OrderPlacedEvent;
import project.scaler.capstone.event.KafkaEvents.PaymentCompletedEvent;
import project.scaler.capstone.event.KafkaEvents.UserRegisteredEvent;

@Service
public class NotificationSenderService {

    private static final Logger log = LoggerFactory.getLogger(NotificationSenderService.class);

    public void sendWelcomeNotification(UserRegisteredEvent event) {
        // TODO: Swap in JavaMailSender or AWS SES client when ready
        log.info("[WELCOME EMAIL] To={} | Name={} {} | UserId={} | RegisteredAt={}",
                event.email(), event.firstName(), event.lastName(), event.userId(), event.registeredAt());
    }

    public void sendOrderPlacedNotification(OrderPlacedEvent event) {
        log.info("[ORDER PLACED] OrderRef={} | UserId={} | TotalAmount={} | Status={}",
                event.orderReference(), event.userId(), event.totalAmount(), event.status());
    }

    public void sendPaymentCompletedNotification(PaymentCompletedEvent event) {
        log.info("[PAYMENT RECEIPT] OrderRef={} | TxnId={} | Amount={} | Status={}",
                event.orderReference(), event.transactionId(), event.amount(), event.status());
    }
}