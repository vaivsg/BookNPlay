package com.booknplay.booking.service;

import com.booknplay.booking.client.TurfCatalogClient;
import com.booknplay.booking.client.TurfSummary;
import com.booknplay.booking.domain.Booking;
import com.booknplay.booking.domain.BookingStatus;
import com.booknplay.booking.dto.BookingRequest;
import com.booknplay.booking.dto.BookingResponse;
import com.booknplay.booking.dto.BookingSearchCriteria;
import com.booknplay.booking.dto.TurfSearchResult;
import com.booknplay.booking.events.BookingEvent;
import com.booknplay.booking.repository.BookingRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Service
public class BookingApplicationService {

    private final BookingRepository bookingRepository;
    private final KafkaTemplate<String, BookingEvent> kafkaTemplate;
    private final TurfCatalogClient turfCatalogClient;
    private final ExecutorService searchExecutor;
    private final BookingLockManager bookingLockManager;
    private final String bookingTopic;
    private final double defaultRadius;

    public BookingApplicationService(BookingRepository bookingRepository,
                                     KafkaTemplate<String, BookingEvent> kafkaTemplate,
                                     TurfCatalogClient turfCatalogClient,
                                     ExecutorService searchExecutor,
                                     BookingLockManager bookingLockManager,
                                     @Value("${booknplay.kafka.topics.booking-events:booking-events}") String bookingTopic,
                                     @Value("${booknplay.booking.search.radius-km:10}") double defaultRadius) {
        this.bookingRepository = bookingRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.turfCatalogClient = turfCatalogClient;
        this.searchExecutor = searchExecutor;
        this.bookingLockManager = bookingLockManager;
        this.bookingTopic = bookingTopic;
        this.defaultRadius = defaultRadius;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        String lockKey = buildLockKey(request);
        boolean locked = bookingLockManager.tryLock(lockKey, Duration.ofMinutes(15));
        if (!locked) {
            throw new IllegalStateException("Slot is being booked currently. Please retry.");
        }

        try {
            List<Booking> overlaps = bookingRepository.lockOverlapping(
                    request.turfId(), request.startTime(), request.endTime());
            if (!overlaps.isEmpty()) {
                throw new IllegalStateException("Slot already booked");
            }

            TurfSummary turf = getTurfSummary(request.turfId())
                    .orElseThrow(() -> new IllegalStateException("Turf not found or not approved"));

            Booking booking = new Booking();
            booking.setTurfId(request.turfId());
            booking.setUserId(request.userId());
            booking.setStartTime(request.startTime());
            booking.setEndTime(request.endTime());
            booking.setStatus(BookingStatus.CREATED);
            booking.setTotalPrice(calculatePrice(turf.basePrice(), request.startTime(), request.endTime()));

            Booking saved = bookingRepository.save(booking);
            publishEvent(saved);
            return toResponse(saved);
        } finally {
            bookingLockManager.release(lockKey);
        }
    }

    public List<BookingResponse> pastBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByStartTimeDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TurfSearchResult> searchTurfs(BookingSearchCriteria criteria) {
        double radius = criteria.radiusKm() > 0 ? criteria.radiusKm() : defaultRadius;
        List<TurfSummary> turfs = turfCatalogClient.fetchApproved(criteria.indoorOnly());

        List<CompletableFuture<TurfSearchResult>> futures = turfs.stream()
                .map(turf -> CompletableFuture.supplyAsync(() ->
                        toSearchResult(criteria.latitude(), criteria.longitude(), turf), searchExecutor))
                .toList();

        return futures.stream()
                .map(CompletableFuture::join)
                .filter(result -> result.distanceKm() <= radius)
                .sorted(Comparator.comparingDouble(TurfSearchResult::distanceKm))
                .toList();
    }

    private TurfSearchResult toSearchResult(double latitude, double longitude, TurfSummary turf) {
        double distance = haversine(latitude, longitude, turf.latitude(), turf.longitude());
        return new TurfSearchResult(turf.id(), turf.name(), turf.latitude(), turf.longitude(), distance, turf.basePrice(), turf.indoor());
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private Optional<TurfSummary> getTurfSummary(Long turfId) {
        return turfCatalogClient.fetchApproved(null).stream()
                .filter(turf -> turf.id().equals(turfId))
                .findFirst();
    }

    private void publishEvent(Booking booking) {
        kafkaTemplate.send(bookingTopic, new BookingEvent(
                booking.getId(),
                booking.getTurfId(),
                booking.getUserId(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getStatus(),
                booking.getTotalPrice(),
                booking.getUpdatedAt()));
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getTurfId(),
                booking.getUserId(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getStatus(),
                booking.getTotalPrice(),
                booking.getPaymentId(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }

    private String buildLockKey(BookingRequest request) {
        return "booking:lock:" + request.turfId() + ":" + request.startTime() + ":" + request.endTime();
    }

    private BigDecimal calculatePrice(BigDecimal basePrice, LocalDateTime startTime, LocalDateTime endTime) {
        long minutes = Duration.between(startTime, endTime).toMinutes();
        if (minutes <= 0) {
            throw new IllegalStateException("Invalid time range");
        }
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        return basePrice.multiply(hours).setScale(2, RoundingMode.HALF_UP);
    }
}

