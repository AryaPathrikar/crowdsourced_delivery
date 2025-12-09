package com.crowddelivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main Spring Boot application class for Crowd Delivery System.
 * Enables async processing for event-driven notifications.
 */
@SpringBootApplication
@EnableAsync
public class CrowdDeliveryApplication {
    public static void main(String[] args) {
        SpringApplication.run(CrowdDeliveryApplication.class, args);
    }
}

