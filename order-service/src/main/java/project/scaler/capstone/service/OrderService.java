package project.scaler.capstone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.scaler.capstone.dto.OrderDTOs.*;
import project.scaler.capstone.event.KafkaEvents.CartCheckoutEvent;
import project.scaler.capstone.event.KafkaEvents.OrderPlacedEvent;
import project.scaler.capstone.event.KafkaEvents.PaymentCompletedEvent;
import project.scaler.capstone.model.Order;
import project.scaler.capstone.model.Order.OrderStatus;
import project.scaler.capstone.model.OrderItem;
import project.scaler.capstone.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    public OrderService(OrderRepository orderRepository,
                        OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
    }

    @Transactional
    public void createOrderFromCheckout(CartCheckoutEvent event) {
        if (orderRepository.findByOrderReference(event.orderReference()).isPresent()) {
            log.warn("Duplicate CartCheckoutEvent ignored for orderReference={}", event.orderReference());
            return;
        }

        Order order = new Order();
        order.setUserId(event.userId());
        order.setOrderReference(event.orderReference());
        order.setDeliveryAddress(event.deliveryAddress());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal computedTotal = BigDecimal.ZERO;
        if (event.items() != null) {
            for (var snap : event.items()) {
                OrderItem item = new OrderItem();
                item.setProductId(snap.productId());
                item.setProductName(snap.productName());
                item.setQuantity(snap.quantity());
                item.setPrice(snap.unitPrice());
                order.addItem(item);

                if (snap.unitPrice() != null && snap.quantity() != null) {
                    computedTotal = computedTotal.add(
                            snap.unitPrice().multiply(BigDecimal.valueOf(snap.quantity()))
                    );
                }
            }
        }

        BigDecimal finalTotal = event.totalAmount() != null ? event.totalAmount() : computedTotal;
        order.setTotalAmount(finalTotal);

        Order savedOrder = orderRepository.save(order);
        log.info("Created PENDING order id={} orderReference={} for userId={}",
                savedOrder.getId(), savedOrder.getOrderReference(), savedOrder.getUserId());

        OrderPlacedEvent placedEvent = new OrderPlacedEvent(
                savedOrder.getOrderReference(),
                savedOrder.getUserId(),
                savedOrder.getTotalAmount(),
                savedOrder.getStatus().name(),
                LocalDateTime.now()
        );
        orderEventProducer.publishOrderPlaced(placedEvent);
    }

    @Transactional
    public void updateOrderStatusFromPayment(PaymentCompletedEvent event) {
        Order order = orderRepository.findByOrderReference(event.orderReference())
                .orElseThrow(() -> new RuntimeException("Order not found for reference: " + event.orderReference()));

        if ("SUCCESS".equalsIgnoreCase(event.status())) {
            order.setStatus(OrderStatus.CONFIRMED);
        } else {
            order.setStatus(OrderStatus.CANCELLED);
        }

        orderRepository.save(order);
        log.info("Updated orderReference={} status={} from payment txnId={}",
                order.getOrderReference(), order.getStatus(), event.transactionId());
    }

    public List<OrderResponse> getOrderHistory(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public OrderTrackingResponse trackOrder(String orderReference) {
        Order order = orderRepository.findByOrderReference(orderReference)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        LocalDateTime baseDate = order.getOrderDate() != null ? order.getOrderDate() : LocalDateTime.now();
        return new OrderTrackingResponse(
                order.getOrderReference(),
                order.getStatus(),
                baseDate.plusDays(5).toString()
        );
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProductId(),
                        i.getProductName(),
                        i.getQuantity(),
                        i.getPrice()
                ))
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getOrderReference(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getDeliveryAddress(),
                order.getOrderDate(),
                items
        );
    }
}