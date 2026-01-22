package com.booknplay.reporting.repository;

import com.booknplay.reporting.domain.BookingSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface BookingSnapshotRepository extends JpaRepository<BookingSnapshot, Long> {

    List<BookingSnapshot> findByOccurredAtBetween(Instant start, Instant end);
}

