package com.booknplay.turf.service;

import com.booknplay.turf.domain.OnboardingStatus;
import com.booknplay.turf.domain.Turf;
import com.booknplay.turf.domain.TurfSlot;
import com.booknplay.turf.dto.TurfApprovalRequest;
import com.booknplay.turf.dto.TurfRequest;
import com.booknplay.turf.dto.TurfResponse;
import com.booknplay.turf.dto.TurfSlotRequest;
import com.booknplay.turf.dto.TurfSlotResponse;
import com.booknplay.turf.events.OnboardingStatusChangedEvent;
import com.booknplay.turf.repository.TurfRepository;
import com.booknplay.turf.repository.TurfSlotRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import java.util.Objects;

import java.util.List;
import java.util.Set;

@Service
public class TurfManagementService {

    private final @NonNull TurfRepository turfRepository;
    private final @NonNull TurfSlotRepository turfSlotRepository;
    private final @NonNull KafkaTemplate<String, OnboardingStatusChangedEvent> kafkaTemplate;
    private final @NonNull String onboardingTopic;

    public TurfManagementService(TurfRepository turfRepository,
                                 TurfSlotRepository turfSlotRepository,
                                 KafkaTemplate<String, OnboardingStatusChangedEvent> kafkaTemplate,
                                 @Value("${booknplay.kafka.topics.onboarding-status:onboarding-status}") String onboardingTopic) {
        this.turfRepository = Objects.requireNonNull(turfRepository, "turfRepository must not be null");
        this.turfSlotRepository = Objects.requireNonNull(turfSlotRepository, "turfSlotRepository must not be null");
        this.kafkaTemplate = Objects.requireNonNull(kafkaTemplate, "kafkaTemplate must not be null");
        this.onboardingTopic = Objects.requireNonNull(onboardingTopic, "onboardingTopic must not be null");
    }

    @Transactional
    public TurfResponse createTurf(TurfRequest request) {
        Turf turf = new Turf();
        turf.setOwnerId(request.ownerId());
        turf.setName(request.name());
        turf.setAddress(request.address());
        turf.setLatitude(request.latitude());
        turf.setLongitude(request.longitude());
        turf.setIndoor(request.indoor());
        turf.setSportTypes(request.sportTypes() == null ? Set.of() : request.sportTypes());
        turf.setBasePrice(request.basePrice());
        Turf saved = turfRepository.save(turf);
        publishOnboardingEvent(saved, "New turf onboarding request");
        return toResponse(saved);
    }

    @Transactional
    public TurfResponse updateTurf(Long turfId, TurfRequest request) {
        Turf turf = turfRepository.lockById(turfId)
                .orElseThrow(() -> new EntityNotFoundException("Turf not found"));
        if (!turf.getOwnerId().equals(request.ownerId())) {
            throw new IllegalStateException("Owner mismatch");
        }
        turf.setName(request.name());
        turf.setAddress(request.address());
        turf.setLatitude(request.latitude());
        turf.setLongitude(request.longitude());
        turf.setIndoor(request.indoor());
        turf.setSportTypes(request.sportTypes());
        turf.setBasePrice(request.basePrice());
        Turf saved = turfRepository.save(turf);
        return toResponse(saved);
    }

    public List<TurfResponse> findByOwner(Long ownerId) {
        return turfRepository.findByOwnerId(ownerId).stream().map(this::toResponse).toList();
    }

    public List<TurfResponse> listPending() {
        return turfRepository.findByStatus(OnboardingStatus.PENDING).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TurfResponse> listApproved(Boolean indoorOnly) {
        return turfRepository.findByStatusWithIndoorFilter(OnboardingStatus.APPROVED, indoorOnly)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TurfResponse> listAll() {
        return turfRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TurfResponse changeStatus(Long turfId, TurfApprovalRequest request) {
        Turf turf = turfRepository.lockById(turfId)
                .orElseThrow(() -> new EntityNotFoundException("Turf not found"));
        turf.setStatus(request.status());
        Turf saved = turfRepository.save(turf);
        publishOnboardingEvent(saved, request.remarks());
        return toResponse(saved);
    }

    @Transactional
    public TurfSlotResponse addSlot(Long turfId, TurfSlotRequest request) {
        Turf turf = turfRepository.lockById(turfId)
                .orElseThrow(() -> new EntityNotFoundException("Turf not found"));
        if (turfSlotRepository.existsByTurfAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
                turf, request.endTime(), request.startTime())) {
            throw new IllegalStateException("Overlapping slot defined");
        }
        TurfSlot slot = new TurfSlot();
        slot.setTurf(turf);
        slot.setStartTime(request.startTime());
        slot.setEndTime(request.endTime());
        slot.setPrice(request.price());
        TurfSlot saved = turfSlotRepository.save(slot);
        return new TurfSlotResponse(saved.getId(), saved.getStartTime(), saved.getEndTime(), saved.getPrice(), saved.isAvailable());
    }

    public List<TurfSlotResponse> listSlots(@NonNull Long turfId) {
        Turf turf = turfRepository.findById(turfId)
                .orElseThrow(() -> new EntityNotFoundException("Turf not found"));
        return turfSlotRepository.findByTurf(turf).stream()
                .map(slot -> new TurfSlotResponse(slot.getId(), slot.getStartTime(), slot.getEndTime(), slot.getPrice(), slot.isAvailable()))
                .toList();
    }

    @SuppressWarnings("NullAway")
    private void publishOnboardingEvent(@NonNull Turf turf, @Nullable String remarks) {
        String eventRemarks = Objects.requireNonNullElse(remarks, "");
        kafkaTemplate.send(onboardingTopic, new OnboardingStatusChangedEvent(
                turf.getId(), turf.getOwnerId(), turf.getStatus(), eventRemarks, turf.getUpdatedAt()));
    }

    @SuppressWarnings("NullAway")
    private @NonNull TurfResponse toResponse(@NonNull Turf turf) {
        Long turfIdValue = turf.getId();
        if (turfIdValue == null) {
            throw new IllegalStateException("turf id must not be null");
        }
        long turfId = turfIdValue;

        Long ownerIdValue = turf.getOwnerId();
        if (ownerIdValue == null) {
            throw new IllegalStateException("owner id must not be null");
        }
        long ownerId = ownerIdValue;

        String nameValue = turf.getName();
        if (nameValue == null) {
            nameValue = "";
        }
        String name = nameValue;
        return new TurfResponse(
                turfId,
                ownerId,
                name,
                turf.getAddress(),
                turf.getLatitude(),
                turf.getLongitude(),
                turf.isIndoor(),
                turf.getSportTypes(),
                turf.getStatus(),
                turf.getBasePrice(),
                turf.getCreatedAt(),
                turf.getUpdatedAt()
        );
    }
}

