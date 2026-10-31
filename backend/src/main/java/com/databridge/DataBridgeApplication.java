package com.databridge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class DataBridgeApplication {
    public static void main(String[] args) {
        SpringApplication.run(DataBridgeApplication.class, args);
    }
}

