package com.cloudkitchens;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

/**
 * Main application class for the Kitchen Challenge system.
 * A real-time food order fulfillment system with database persistence,
 * retry policies, and comprehensive action tracking.
 */
@SpringBootApplication
@EnableRetry
public class KitchenChallengeApplication {
    
    /**
     * Main entry point for the application.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(KitchenChallengeApplication.class, args);
    }
}
