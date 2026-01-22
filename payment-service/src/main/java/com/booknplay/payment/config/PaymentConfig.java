package com.booknplay.payment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class PaymentConfig {

    @Bean(destroyMethod = "shutdown")
    public ExecutorService paymentExecutor(@Value("${booknplay.payment.executor.pool-size:8}") int poolSize) {
        return Executors.newFixedThreadPool(poolSize);
    }
}

