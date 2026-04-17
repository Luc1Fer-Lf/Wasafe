package com.wasafe.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class WasafeGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(WasafeGatewayApplication.class, args);
    }
}