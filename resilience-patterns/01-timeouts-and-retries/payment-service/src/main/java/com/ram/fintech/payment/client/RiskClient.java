package com.ram.fintech.payment.client;

import com.ram.fintech.payment.dto.RiskAssessment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Component
public class RiskClient {
    private final RestClient restClient;

    public RiskClient(RestClient.Builder builder,
                      @Value("${clients.risk.base-url}") String baseUrl,
                      @Value("${clients.risk.connect-timeout:500ms}") Duration connectTimeout,
                      @Value("${clients.risk.read-timeout:1200ms}") Duration readTimeout) {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        this.restClient = builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    public RiskAssessment assess(String customerId) {
        return restClient.get()
                .uri("/api/risk/{customerId}", customerId)
                .retrieve()
                .body(RiskAssessment.class);
    }
}
