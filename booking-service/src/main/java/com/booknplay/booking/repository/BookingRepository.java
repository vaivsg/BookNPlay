package com.booknplay.booking.repository;

import com.booknplay.booking.domain.Booking;
import com.booknplay.booking.domain.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(name = "Booking.lockSlot")
    List<Booking> lockOverlapping(@Param("turfId") Long turfId,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime);

    List<Booking> findByUserIdOrderByStartTimeDesc(Long userId);

    long countByStatusAndStartTimeBetween(BookingStatus status, LocalDateTime start, LocalDateTime end);
}

