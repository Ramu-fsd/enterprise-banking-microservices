package com.ram.fintech.payment;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class AccountApiClientConfig {

    @Bean
    RestClient accountRestClient(
            @Value("${account-api.base-url}") String baseUrl,
            @Value("${account-api.key-store}") String keyStorePath,
            @Value("${account-api.key-store-password}") String keyStorePassword,
            @Value("${account-api.trust-store}") String trustStorePath,
            @Value("${account-api.trust-store-password}") String trustStorePassword) throws Exception {

        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream input = Files.newInputStream(Path.of(keyStorePath))) {
            keyStore.load(input, keyStorePassword.toCharArray());
        }

        KeyStore trustStore = KeyStore.getInstance("PKCS12");
        try (InputStream input = Files.newInputStream(Path.of(trustStorePath))) {
            trustStore.load(input, trustStorePassword.toCharArray());
        }

        KeyManagerFactory keyManagers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagers.init(keyStore, keyStorePassword.toCharArray());

        TrustManagerFactory trustManagers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trustManagers.init(trustStore);

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(keyManagers.getKeyManagers(), trustManagers.getTrustManagers(), null);

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setSslBundle(null);
        requestFactory.setConnectTimeout(2000);
        requestFactory.setReadTimeout(3000);

        // Use JDK HttpClient to attach the configured SSLContext.
        java.net.http.HttpClient httpClient = java.net.http.HttpClient.newBuilder()
                .sslContext(sslContext)
                .connectTimeout(java.time.Duration.ofSeconds(2))
                .build();

        org.springframework.http.client.JdkClientHttpRequestFactory jdkFactory =
                new org.springframework.http.client.JdkClientHttpRequestFactory(httpClient);
        jdkFactory.setReadTimeout(java.time.Duration.ofSeconds(3));

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(jdkFactory)
                .build();
    }
}
