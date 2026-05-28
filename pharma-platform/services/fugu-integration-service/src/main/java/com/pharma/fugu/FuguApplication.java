package com.pharma.fugu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class FuguApplication {

    public static void main(String[] args) {
        SpringApplication.run(FuguApplication.class, args);
    }
}
