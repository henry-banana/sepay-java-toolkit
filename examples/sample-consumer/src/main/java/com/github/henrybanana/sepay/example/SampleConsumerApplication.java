package com.github.henrybanana.sepay.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sample Spring Boot consumer application for the SePay Java toolkit.
 */
@SpringBootApplication
public class SampleConsumerApplication {

    /**
     * Starts the sample consumer application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(SampleConsumerApplication.class, args);
    }
}
