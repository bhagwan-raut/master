package com.bhagwan.ems.discoveryserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Service registry (Eureka).
 *
 * Each service registers its name, host and port here when it starts and
 * keeps sending heartbeats. Callers look up "employee-service" by name,
 * so no service needs another service's URL hardcoded.
 * Dashboard: http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServerApplication.class, args);
    }
}
