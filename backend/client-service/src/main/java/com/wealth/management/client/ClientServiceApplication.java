package com.wealth.management.client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Client Service main application entry point.
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.wealth.management.client",
        "com.wealth.management.common"
})
public class ClientServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientServiceApplication.class, args);
    }
}
