package com.factory.events;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application for Machine Events Backend.
 * 
 * This application provides REST APIs for ingesting and querying
 * factory machine events with deduplication, validation, and statistics.
 */
@SpringBootApplication
public class MachineEventsApplication {

    public static void main(String[] args) {
        SpringApplication.run(MachineEventsApplication.class, args);
    }
}

