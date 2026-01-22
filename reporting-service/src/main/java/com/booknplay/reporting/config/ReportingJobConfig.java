package com.booknplay.reporting.config;

import com.booknplay.reporting.repository.BookingSnapshotRepository;
import com.booknplay.reporting.repository.PaymentSnapshotRepository;
import com.booknplay.reporting.domain.BookingSnapshot;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.transaction.PlatformTransactionManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableBatchProcessing
public class ReportingJobConfig {

    @Bean
    public Job dailyReportJob(@NonNull JobRepository jobRepository, @NonNull Step dailyReportStep) {
        return new JobBuilder("dailyReportJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(dailyReportStep)
                .build();
    }

    @Bean
    public Step dailyReportStep(@NonNull JobRepository jobRepository,
                                @NonNull PlatformTransactionManager transactionManager,
                                @NonNull BookingSnapshotRepository bookingRepository,
                                @NonNull PaymentSnapshotRepository paymentRepository,
                                @Value("${booknplay.reporting.output-dir:reports}") String outputDir) {
        return new StepBuilder("dailyReportStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    LocalDate reportDate = LocalDate.now().minusDays(1);
                    Instant start = reportDate.atStartOfDay().toInstant(ZoneOffset.UTC);
                    Instant end = reportDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);

                    var bookings = bookingRepository.findByOccurredAtBetween(start, end);
                    var payments = paymentRepository.findByOccurredAtBetween(start, end);

                    long totalBookings = bookings.size();
                    long confirmedBookings = bookings.stream().filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus())).count();
                    long cancelledBookings = bookings.stream().filter(b -> "CANCELLED".equalsIgnoreCase(b.getStatus())).count();
                    var revenue = payments.stream()
                            .filter(p -> "SUCCESS".equalsIgnoreCase(p.getStatus()))
                            .map(payment -> payment.getAmount())
                            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

                    double occupancyRate = bookings.stream()
                            .collect(Collectors.groupingBy(BookingSnapshot::getTurfId, Collectors.counting()))
                            .values().stream()
                            .mapToLong(Long::longValue)
                            .average().orElse(0);

                    Map<String, Object> data = Map.of(
                            "date", reportDate,
                            "total_bookings", totalBookings,
                            "confirmed_bookings", confirmedBookings,
                            "cancelled_bookings", cancelledBookings,
                            "successful_payments", payments.stream().filter(p -> "SUCCESS".equalsIgnoreCase(p.getStatus())).count(),
                            "total_revenue", revenue,
                            "average_bookings_per_turf", occupancyRate
                    );

                    writeReport(outputDir, reportDate, data);
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    private void writeReport(String outputDir, LocalDate date, Map<String, Object> data) throws IOException {
        Path directory = Path.of(outputDir);
        Files.createDirectories(directory);
        Path file = directory.resolve("financial-report-" + date + ".csv");
        StringBuilder builder = new StringBuilder();
        data.forEach((key, value) -> builder.append(key).append(',').append(value).append('\n'));
        Files.writeString(file, builder.toString());
    }
}

