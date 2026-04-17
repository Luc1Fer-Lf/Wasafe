package com.wasafe.core;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.wasafe.api.client")
@MapperScan("com.wasafe.core.mapper")
@SpringBootApplication
public class WasafeCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(WasafeCoreApplication.class, args);
    }

}
