package project.scaler.capstone.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class KafkaEvents {

    public record UserRegisteredEvent(
            Long userId,
            String email,
            String firstName,
            String lastName,
            LocalDateTime registeredAt
    ) {}

    public record CartItemSnapshot(
            Long productId,
            String productName,
            Integer quantity,
            BigDecimal unitPrice
    ) {}

    public record CartCheckoutEvent(
            Long userId,
            String orderReference,
            String deliveryAddress,
            String paymentMethod,
            BigDecimal totalAmount,
            List<CartItemSnapshot> items,
            LocalDateTime checkedOutAt
    ) {}

    public record OrderPlacedEvent(
            String orderReference,
            Long userId,
            BigDecimal totalAmount,
            String status,
            LocalDateTime placedAt
    ) {}

    public record PaymentCompletedEvent(
            String orderReference,
            String transactionId,
            BigDecimal amount,
            String status,
            LocalDateTime paidAt
    ) {}
}