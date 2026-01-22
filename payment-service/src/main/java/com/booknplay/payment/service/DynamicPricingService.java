package com.booknplay.payment.service;

import com.booknplay.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DynamicPricingService {

    private final PaymentRepository paymentRepository;
    private final double holidayMultiplier;
    private final double peakMultiplier;
    private final Set<LocalDate> holidays;

    public DynamicPricingService(PaymentRepository paymentRepository,
                                 @Value("${booknplay.payment.dynamic.holiday-multiplier:1.25}") double holidayMultiplier,
                                 @Value("${booknplay.payment.dynamic.peak-hour-multiplier:1.15}") double peakMultiplier,
                                 @Value("${booknplay.payment.dynamic.holidays:}") String holidayList) {
        this.paymentRepository = paymentRepository;
        this.holidayMultiplier = holidayMultiplier;
        this.peakMultiplier = peakMultiplier;
        this.holidays = Arrays.stream(holidayList.split(","))
                .filter(entry -> !entry.isBlank())
                .map(LocalDate::parse)
                .collect(Collectors.toSet());
    }

    public BigDecimal applyDynamicPricing(BigDecimal baseAmount, LocalDateTime bookingStartTime) {
        BigDecimal amount = baseAmount;

        if (bookingStartTime != null && isHoliday(bookingStartTime.toLocalDate())) {
            amount = amount.multiply(BigDecimal.valueOf(holidayMultiplier));
        }

        if (bookingStartTime != null && isPeakHour(bookingStartTime.toLocalTime())) {
            amount = amount.multiply(BigDecimal.valueOf(peakMultiplier));
        }

        double demandFactor = calculateDemandFactor();
        amount = amount.multiply(BigDecimal.valueOf(demandFactor));

        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isHoliday(LocalDate date) {
        return holidays.contains(date);
    }

    private boolean isPeakHour(LocalTime time) {
        return time.getHour() >= 17 && time.getHour() <= 22;
    }

    private double calculateDemandFactor() {
        LocalDateTime now = LocalDateTime.now();
        long recentPayments = paymentRepository.count();
        double factor = 1 + Math.min(recentPayments / 1000.0, 0.25);
        return Math.max(1.0, factor);
    }
}

