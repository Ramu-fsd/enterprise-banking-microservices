package com.ram.fintech.payment.client;

import com.ram.fintech.payment.dto.RiskAssessment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Component
public class RiskClient {
    private final RestClient client;
    public RiskClient(RestClient.Builder builder,
                      @Value("${clients.risk.base-url}") String baseUrl,
                      @Value("${clients.risk.connect-timeout:500ms}") Duration connectTimeout,
                      @Value("${clients.risk.read-timeout:1000ms}") Duration readTimeout) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        this.client = builder.baseUrl(baseUrl).requestFactory(factory).build();
    }
    public RiskAssessment assess(String customerId) {
        return client.get().uri("/api/risk/{customerId}", customerId)
                .retrieve().body(RiskAssessment.class);
    }
}
