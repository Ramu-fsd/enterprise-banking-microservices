package com.ram.apigateway.gateway;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimitConfiguration {

    /**
     * Learning-only resolver. In production derive this from a verified JWT
     * claim or authenticated principal, never from a caller-controlled header.
     */
    @Bean
    KeyResolver demoClientKeyResolver() {
        return exchange -> Mono.justOrEmpty(
                        exchange.getRequest().getHeaders().getFirst("X-Client-Id"))
                .filter(value -> !value.isBlank())
                .defaultIfEmpty("anonymous");
    }
}
