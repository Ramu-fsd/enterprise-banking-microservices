package com.ram.fintech.distributedcache;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@SpringBootApplication
public class AdvancedCachingApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdvancedCachingApplication.class, args);
    }
}
