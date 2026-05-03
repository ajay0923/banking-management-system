package com.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.retry.annotation.EnableRetry;

@EnableAsync
@EnableRetry
@SpringBootApplication
public class BankingSystemApplication {

    /**
     * Boots the Spring application context, web server, security, and persistence layers.
     */
    public static void main(String[] args) {
        SpringApplication.run(BankingSystemApplication.class, args);
    }
}
