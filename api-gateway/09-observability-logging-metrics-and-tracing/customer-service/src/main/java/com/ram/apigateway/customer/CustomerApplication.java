package com.ram.apigateway.customer;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
@RestController
@RequestMapping("/customers")
public class CustomerApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(CustomerApplication.class);
        app.setDefaultProperties(Map.of("server.port", "8082"));
        app.run(args);
    }

    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable String id) {
        return new CustomerResponse(id, "RETAIL", "ACTIVE");
    }

    public record CustomerResponse(String customerId, String segment, String status) {}
}
