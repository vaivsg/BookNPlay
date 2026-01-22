package com.booknplay.reporting.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.lang.NonNull;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class ReportingJobScheduler {

    @NonNull
    private final JobLauncher jobLauncher;
    @NonNull
    private final Job dailyReportJob;

    public ReportingJobScheduler(@NonNull JobLauncher jobLauncher,
                                 @Qualifier("dailyReportJob") @NonNull Job dailyReportJob) {
        this.jobLauncher = jobLauncher;
        this.dailyReportJob = dailyReportJob;
    }

    @Scheduled(cron = "${booknplay.reporting.cron:0 0 2 * * *}")
    public void runJob() throws Exception {
        jobLauncher.run(dailyReportJob, new org.springframework.batch.core.JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters());
    }
}

