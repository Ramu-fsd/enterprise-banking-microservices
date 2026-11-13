package com.example.kafkatransactions.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTransactionManager;
import org.springframework.kafka.core.ProducerFactory;
@Configuration
public class KafkaTransactionConfig {
 @Bean
 public KafkaTransactionManager<String,?> kafkaTransactionManager(ProducerFactory<String,?> producerFactory) {
  return new KafkaTransactionManager<>(producerFactory);
 }
}
