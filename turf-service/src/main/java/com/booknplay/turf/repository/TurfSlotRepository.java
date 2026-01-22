package com.booknplay.turf.repository;

import com.booknplay.turf.domain.Turf;
import com.booknplay.turf.domain.TurfSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TurfSlotRepository extends JpaRepository<TurfSlot, Long> {

    List<TurfSlot> findByTurf(Turf turf);

    boolean existsByTurfAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(Turf turf, LocalDateTime start, LocalDateTime end);
}

