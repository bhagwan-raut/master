package com.bhagwan.ems.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway: the single entry point for every client request.
 *
 * Clients only know http://localhost:8080. The gateway matches the path
 * (see config/api-gateway.yml in the config-server), finds a live instance
 * of the right service in Eureka and forwards the request.
 * Later phases add JWT checks and login rate limiting here, so that
 * cross-cutting concerns are handled once instead of in every service.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
