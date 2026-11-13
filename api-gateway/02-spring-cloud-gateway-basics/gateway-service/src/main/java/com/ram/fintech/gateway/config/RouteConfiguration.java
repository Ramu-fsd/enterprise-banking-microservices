package com.ram.fintech.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfiguration {

    @Bean
    RouteLocator bankingRoutes(
            RouteLocatorBuilder builder,
            @Value("${services.account.base-url}") String accountBaseUrl,
            @Value("${services.customer.base-url}") String customerBaseUrl) {

        return builder.routes()
            .route("account-service-route", route -> route
                .path("/api/accounts/**")
                .filters(filters -> filters.stripPrefix(1))
                .uri(accountBaseUrl))
            .route("customer-service-route", route -> route
                .path("/api/customers/**")
                .filters(filters -> filters.stripPrefix(1))
                .uri(customerBaseUrl))
            .build();
    }
}
