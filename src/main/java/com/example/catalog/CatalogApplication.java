package com.example.catalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservice entry point.
 * <p>
 * {@code @SpringBootApplication} enables Spring auto-configuration, component
 * scanning (@Controller, @Service, @Repository) within this package and its
 * subpackages, and starts the embedded web server.
 */
@SpringBootApplication
public class CatalogApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogApplication.class, args);
    }
}
