package com.example.fraud.consumer;
import com.example.fraud.model.FraudAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component
public class FraudAlertConsumer {
 private static final Logger log=LoggerFactory.getLogger(FraudAlertConsumer.class);
 @KafkaListener(topics="${app.kafka.alert-topic}",groupId="fraud-alert-log-consumer")
 public void receive(FraudAlert alert){log.warn("FRAUD ALERT: {}",alert);}
}
