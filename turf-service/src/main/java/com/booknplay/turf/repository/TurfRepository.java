package com.booknplay.turf.repository;

import com.booknplay.turf.domain.OnboardingStatus;
import com.booknplay.turf.domain.Turf;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TurfRepository extends JpaRepository<Turf, Long> {

    List<Turf> findByOwnerId(Long ownerId);

    List<Turf> findByStatus(OnboardingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Turf t where t.id = :id")
    Optional<Turf> lockById(@Param("id") Long id);

    List<Turf> findByStatusAndIndoor(OnboardingStatus status, boolean indoor);

    @Query("""
            select t from Turf t
            where t.status = :status
              and (:indoor is null or t.indoor = :indoor)
            """)
    List<Turf> findByStatusWithIndoorFilter(@Param("status") OnboardingStatus status,
                                            @Param("indoor") Boolean indoor);
}

