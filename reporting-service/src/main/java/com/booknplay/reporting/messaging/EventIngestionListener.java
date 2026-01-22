package com.booknplay.reporting.messaging;

import com.booknplay.reporting.domain.BookingSnapshot;
import com.booknplay.reporting.domain.PaymentSnapshot;
import com.booknplay.reporting.repository.BookingSnapshotRepository;
import com.booknplay.reporting.repository.PaymentSnapshotRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EventIngestionListener {

    private final BookingSnapshotRepository bookingSnapshotRepository;
    private final PaymentSnapshotRepository paymentSnapshotRepository;

    public EventIngestionListener(BookingSnapshotRepository bookingSnapshotRepository,
                                  PaymentSnapshotRepository paymentSnapshotRepository) {
        this.bookingSnapshotRepository = bookingSnapshotRepository;
        this.paymentSnapshotRepository = paymentSnapshotRepository;
    }

    @KafkaListener(topics = "${booknplay.kafka.topics.booking-events:booking-events}", groupId = "reporting-service")
    public void consumeBooking(BookingEventPayload event) {
        BookingSnapshot snapshot = new BookingSnapshot();
        snapshot.setBookingId(event.bookingId());
        snapshot.setTurfId(event.turfId());
        snapshot.setUserId(event.userId());
        snapshot.setStatus(event.status());
        snapshot.setTotalPrice(event.totalPrice());
        snapshot.setStartTime(event.startTime());
        snapshot.setEndTime(event.endTime());
        snapshot.setOccurredAt(event.occurredAt() != null ? event.occurredAt() : Instant.now());
        bookingSnapshotRepository.save(snapshot);
    }

    @KafkaListener(topics = "${booknplay.kafka.topics.payment-events:payment-events}", groupId = "reporting-service")
    public void consumePayment(PaymentEventPayload event) {
        PaymentSnapshot snapshot = new PaymentSnapshot();
        snapshot.setPaymentId(event.paymentId());
        snapshot.setBookingId(event.bookingId());
        snapshot.setUserId(event.userId());
        snapshot.setStatus(event.status());
        snapshot.setMethod(event.method());
        snapshot.setAmount(event.amount());
        snapshot.setOccurredAt(event.occurredAt() != null ? event.occurredAt() : Instant.now());
        paymentSnapshotRepository.save(snapshot);
    }

    public record BookingEventPayload(Long bookingId,
                                      Long turfId,
                                      Long userId,
                                      java.time.LocalDateTime startTime,
                                      java.time.LocalDateTime endTime,
                                      java.math.BigDecimal totalPrice,
                                      String status,
                                      Instant occurredAt) {
    }

    public record PaymentEventPayload(Long paymentId,
                                      Long bookingId,
                                      Long userId,
                                      java.math.BigDecimal amount,
                                      String currency,
                                      String method,
                                      String status,
                                      Instant occurredAt) {
    }
}

