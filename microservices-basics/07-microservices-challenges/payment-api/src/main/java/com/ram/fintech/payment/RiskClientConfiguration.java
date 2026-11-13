package com.ram.fintech.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RiskClientConfiguration {
    @Bean
    RestClient riskRestClient(@Value("${risk-service.base-url}") String baseUrl) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(500);
        factory.setReadTimeout(1000);
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }
}
