package com.engineering.metrics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for Engineering Metrics Dashboard
 * 
 * This application provides REST APIs to calculate and display:
 * - Change Failure Rate (CFR)
 * - Mean Time to Recovery (MTTR)
 * 
 * Data is fetched from PagerDuty (incidents) and Jenkins (deployments)
 */
@SpringBootApplication
@EnableScheduling
public class EngineeringMetricsDashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(EngineeringMetricsDashboardApplication.class, args);
    }
}
