package com.bhagwan.ems.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Central configuration server.
 *
 * Every other service asks this server for its settings at startup
 * (GET http://localhost:8888/{application-name}/{profile}).
 * Settings live in one place, so changing a value does not mean editing
 * every service.
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
