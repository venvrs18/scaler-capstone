package project.scaler.capstone.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.scaler.capstone.dto.PaymentDTOs.*;
import project.scaler.capstone.model.Payment;
import project.scaler.capstone.repository.PaymentRepository;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentReceipt processPayment(PaymentRequest request) {
        Payment payment = new Payment();
        payment.setOrderReference(request.orderReference());
        payment.setAmount(BigDecimal.ZERO); // TODO: Populate from order-service / OrderPlacedEvent
        payment.setPaymentMethod(request.paymentMethod());
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        payment.setStatus(Payment.PaymentStatus.SUCCESS);

        Payment savedPayment = paymentRepository.save(payment);

        return new PaymentReceipt(
                savedPayment.getTransactionId(),
                savedPayment.getOrderReference(),
                savedPayment.getAmount(),
                savedPayment.getStatus(),
                savedPayment.getPaymentDate()
        );
    }
}