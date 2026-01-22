package com.booknplay.reporting.repository;

import com.booknplay.reporting.domain.PaymentSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface PaymentSnapshotRepository extends JpaRepository<PaymentSnapshot, Long> {

    List<PaymentSnapshot> findByOccurredAtBetween(Instant start, Instant end);
}

