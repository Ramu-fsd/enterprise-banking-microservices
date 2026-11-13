package com.ram.ha;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class ConfigServerAApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServerAApplication.class, args);
    }
}
