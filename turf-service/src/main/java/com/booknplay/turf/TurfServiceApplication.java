package com.booknplay.turf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class TurfServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TurfServiceApplication.class, args);
    }
}

