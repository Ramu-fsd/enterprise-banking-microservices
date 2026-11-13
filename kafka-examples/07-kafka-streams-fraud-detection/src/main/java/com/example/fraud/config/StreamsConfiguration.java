package com.example.fraud.config;
import com.example.fraud.model.FraudAlert;
import com.example.fraud.model.PaymentTransaction;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.Stores;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JsonSerde;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Configuration
@EnableKafkaStreams
public class StreamsConfiguration {

 @Bean
 public StreamsConfig streamsConfig(
  @Value("${spring.kafka.bootstrap-servers}") String brokers,
  @Value("${app.kafka.application-id}") String appId) {
  Map<String,Object> props=new HashMap<>();
  props.put(StreamsConfig.APPLICATION_ID_CONFIG,appId);
  props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG,brokers);
  props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG,Serdes.StringSerde.class);
  props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG,Serdes.StringSerde.class);
  props.put(StreamsConfig.PROCESSING_GUARANTEE_CONFIG,StreamsConfig.AT_LEAST_ONCE);
  return new StreamsConfig(props);
 }

 @Bean
 public KStream<String,PaymentTransaction> paymentFraudTopology(
  StreamsBuilder builder,
  @Value("${app.kafka.input-topic}") String inputTopic,
  @Value("${app.kafka.alert-topic}") String alertTopic,
  @Value("${app.kafka.window-size-seconds}") long windowSeconds,
  @Value("${app.kafka.max-transactions-per-window}") long maxTransactions,
  @Value("${app.kafka.high-value-threshold}") BigDecimal highValueThreshold) {

  JsonSerde<PaymentTransaction> paymentSerde=new JsonSerde<>(PaymentTransaction.class);
  JsonSerde<FraudAlert> alertSerde=new JsonSerde<>(FraudAlert.class);

  KStream<String,PaymentTransaction> payments=builder.stream(
   inputTopic,Consumed.with(Serdes.String(),paymentSerde));

  // Rule 1: any individual payment above the configured high-value threshold.
  payments.filter((account,event)->event.amount().compareTo(highValueThreshold)>0)
   .mapValues(event->new FraudAlert(UUID.randomUUID().toString(),event.accountId(),
    event.transactionId(),"HIGH_VALUE_TRANSACTION",event.amount(),Instant.now()))
   .to(alertTopic,Produced.with(Serdes.String(),alertSerde));

  // Rule 2: more than N transactions for one account in a tumbling event-time window.
  KStream<String,PaymentTransaction> timestamped=payments.selectKey(
   (key,event)->event.accountId()).transformValues(
    () -> new org.apache.kafka.streams.kstream.ValueTransformerWithKey<>() {
     private org.apache.kafka.streams.processor.ProcessorContext context;
     public void init(org.apache.kafka.streams.processor.ProcessorContext context){this.context=context;}
     public PaymentTransaction transform(String readOnlyKey,PaymentTransaction value){return value;}
     public void close(){}
    });

  KGroupedStream<String,PaymentTransaction> grouped=timestamped
   .groupByKey(Grouped.with(Serdes.String(),paymentSerde));
  TimeWindows windows=TimeWindows.ofSizeAndGrace(Duration.ofSeconds(windowSeconds),Duration.ofSeconds(5));
  grouped.windowedBy(windows)
   .count(Materialized.as("account-transaction-counts"))
   .toStream()
   .filter((windowedKey,count)->count>maxTransactions)
   .map((windowedKey,count)->KeyValue.pair(windowedKey.key(),
    new FraudAlert(UUID.randomUUID().toString(),windowedKey.key(),"WINDOW-"+windowedKey.window().start(),
     "HIGH_TRANSACTION_VELOCITY count="+count,BigDecimal.ZERO,Instant.now())))
   .to(alertTopic,Produced.with(Serdes.String(),alertSerde));

  return payments;
 }
}
