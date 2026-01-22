package com.booknplay.payment.service;

import com.booknplay.payment.domain.Payment;
import com.booknplay.payment.domain.PaymentMethod;
import com.booknplay.payment.domain.PaymentStatus;
import com.booknplay.payment.dto.PaymentRequest;
import com.booknplay.payment.dto.PaymentResponse;
import com.booknplay.payment.events.PaymentEvent;
import com.booknplay.payment.gateway.PaymentGateway;
import com.booknplay.payment.gateway.PaymentGatewayFactory;
import com.booknplay.payment.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Service
public class PaymentProcessingService {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessingService.class);

    private final PaymentRepository paymentRepository;
    private final PaymentGatewayFactory gatewayFactory;
    private final ExecutorService paymentExecutor;
    private final DynamicPricingService dynamicPricingService;
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;
    private final String paymentTopic;
    private final TransactionTemplate transactionTemplate;

    public PaymentProcessingService(PaymentRepository paymentRepository,
                                    PaymentGatewayFactory gatewayFactory,
                                    ExecutorService paymentExecutor,
                                    DynamicPricingService dynamicPricingService,
                                    KafkaTemplate<String, PaymentEvent> kafkaTemplate,
                                    PlatformTransactionManager transactionManager,
                                    @Value("${booknplay.kafka.topics.payment-events:payment-events}") String paymentTopic) {
        this.paymentRepository = paymentRepository;
        this.gatewayFactory = gatewayFactory;
        this.paymentExecutor = paymentExecutor;
        this.dynamicPricingService = dynamicPricingService;
        this.kafkaTemplate = kafkaTemplate;
        this.paymentTopic = paymentTopic;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        Payment payment = new Payment();
        payment.setBookingId(request.bookingId());
        payment.setUserId(request.userId());
        BigDecimal amount = request.amount();
        if (request.applyDynamicPricing()) {
            amount = dynamicPricingService.applyDynamicPricing(amount, request.bookingStartTime());
        }
        payment.setAmount(amount);
        payment.setCurrency(request.currency());
        payment.setMethod(request.method());
        payment.setStatus(PaymentStatus.PROCESSING);

        Payment saved = paymentRepository.save(payment);
        scheduleProcessing(saved.getId(), saved.getMethod());
        return toResponse(saved);
    }

    public PaymentResponse getPayment(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
    }

    public void scheduleProcessing(Long paymentId, PaymentMethod method) {
        CompletableFuture.runAsync(() -> executePayment(paymentId, method), paymentExecutor);
    }

    private void executePayment(Long paymentId, PaymentMethod method) {
        transactionTemplate.executeWithoutResult(status -> {
            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new IllegalStateException("Payment not found"));
            try {
                PaymentGateway gateway = gatewayFactory.resolve(method.name());
                String reference = gateway.process(payment);
                payment.setGatewayReference(reference);
                payment.setStatus(PaymentStatus.SUCCESS);
                paymentRepository.save(payment);
                publishEvent(payment);
                log.info("Payment {} succeeded", paymentId);
            } catch (Exception ex) {
                log.error("Payment {} failed", paymentId, ex);
                payment.setStatus(PaymentStatus.FAILED);
                paymentRepository.save(payment);
                publishEvent(payment);
            }
        });
    }

    private void publishEvent(Payment payment) {
        kafkaTemplate.send(paymentTopic, new PaymentEvent(
                payment.getId(),
                payment.getBookingId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getUpdatedAt()
        ));
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBookingId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getGatewayReference(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}

