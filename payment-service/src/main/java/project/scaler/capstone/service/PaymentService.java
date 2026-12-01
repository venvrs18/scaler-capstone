package project.scaler.capstone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.scaler.capstone.dto.PaymentDTOs.*;
import project.scaler.capstone.event.KafkaEvents.OrderPlacedEvent;
import project.scaler.capstone.event.KafkaEvents.PaymentCompletedEvent;
import project.scaler.capstone.model.Payment;
import project.scaler.capstone.repository.PaymentRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;

    public PaymentService(PaymentRepository paymentRepository,
                          PaymentEventProducer paymentEventProducer) {
        this.paymentRepository = paymentRepository;
        this.paymentEventProducer = paymentEventProducer;
    }

    @Transactional
    public void processOrderPayment(OrderPlacedEvent event) {
        BigDecimal amount = event.totalAmount() != null ? event.totalAmount() : BigDecimal.ZERO;
        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

        Payment payment = new Payment();
        payment.setOrderReference(event.orderReference());
        payment.setAmount(amount);
        // OrderPlacedEvent does not define paymentMethod(); default to CREDIT_CARD or swap in your record's field
        payment.setPaymentMethod("CREDIT_CARD");
        payment.setTransactionId(txnId);
        payment.setStatus(Payment.PaymentStatus.SUCCESS);

        Payment saved = paymentRepository.save(payment);
        log.info("Processed payment id={} txnId={} for orderReference={} amount={}",
                saved.getId(), txnId, event.orderReference(), amount);

        PaymentCompletedEvent completedEvent = new PaymentCompletedEvent(
                event.orderReference(),
                txnId,
                amount,
                saved.getStatus().name(),
                LocalDateTime.now()
        );
        paymentEventProducer.publishPaymentCompleted(completedEvent);
    }

    @Transactional
    public PaymentReceipt processPayment(PaymentRequest request) {
        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        BigDecimal amount = BigDecimal.ZERO;

        Payment payment = new Payment();
        payment.setOrderReference(request.orderReference());
        payment.setAmount(amount);
        payment.setPaymentMethod(request.paymentMethod());
        payment.setTransactionId(txnId);
        payment.setStatus(Payment.PaymentStatus.SUCCESS);

        Payment saved = paymentRepository.save(payment);

        PaymentCompletedEvent completedEvent = new PaymentCompletedEvent(
                request.orderReference(),
                txnId,
                amount,
                saved.getStatus().name(),
                LocalDateTime.now()
        );
        paymentEventProducer.publishPaymentCompleted(completedEvent);

        LocalDateTime paidAt = saved.getPaymentDate() != null ? saved.getPaymentDate() : LocalDateTime.now();
        return new PaymentReceipt(
                saved.getTransactionId(),
                request.orderReference(),
                saved.getAmount(),
                saved.getStatus(),
                paidAt
        );
    }
}